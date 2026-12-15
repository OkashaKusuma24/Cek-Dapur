
-- =====================================================
-- CEK-DAPUR
-- Initial Database Schema
-- =====================================================


-- =====================================================
-- 1. FOOD ITEMS
-- =====================================================

CREATE TABLE public.food_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL DEFAULT auth.uid()
        REFERENCES auth.users(id) ON DELETE CASCADE,

    name TEXT NOT NULL
        CHECK (char_length(btrim(name)) > 0),

    category TEXT,

    quantity NUMERIC(12,3) NOT NULL DEFAULT 0
        CHECK (quantity >= 0),

    unit TEXT NOT NULL
        CHECK (char_length(btrim(unit)) > 0),

    expiry_date DATE,

    storage_location TEXT,

    notes TEXT,

    is_demo BOOLEAN NOT NULL DEFAULT FALSE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);


-- =====================================================
-- 2. STOCK HISTORIES
-- =====================================================

CREATE TABLE public.stock_histories (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL
        REFERENCES auth.users(id) ON DELETE CASCADE,

    -- Intentionally no foreign key so deleted item
    -- identifiers remain available in historical records.
    food_item_id UUID,

    item_name TEXT NOT NULL,

    action TEXT NOT NULL
        CHECK (
            action IN (
                'added',
                'adjusted',
                'used',
                'wasted',
                'restored',
                'deleted'
            )
        ),

    quantity_before NUMERIC(12,3),

    quantity_after NUMERIC(12,3),

    unit TEXT NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);


-- =====================================================
-- 3. INDEXES
-- =====================================================

CREATE INDEX food_items_user_id_idx
    ON public.food_items(user_id);

CREATE INDEX food_items_user_expiry_idx
    ON public.food_items(user_id, expiry_date);

CREATE INDEX stock_histories_user_created_idx
    ON public.stock_histories(user_id, created_at DESC);

CREATE INDEX stock_histories_food_item_idx
    ON public.stock_histories(food_item_id);


-- =====================================================
-- 4. AUTO UPDATE TIMESTAMP
-- =====================================================

CREATE OR REPLACE FUNCTION public.set_updated_at()
RETURNS TRIGGER
LANGUAGE plpgsql
SET search_path = ''
AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$;

CREATE TRIGGER trg_food_items_updated_at
BEFORE UPDATE ON public.food_items
FOR EACH ROW
EXECUTE FUNCTION public.set_updated_at();


-- =====================================================
-- 5. AUTOMATIC STOCK HISTORY
-- =====================================================

CREATE OR REPLACE FUNCTION public.log_food_item_history()
RETURNS TRIGGER
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
DECLARE
    v_action TEXT;
BEGIN

    IF TG_OP = 'INSERT' THEN

        INSERT INTO public.stock_histories (
            user_id,
            food_item_id,
            item_name,
            action,
            quantity_before,
            quantity_after,
            unit
        )
        VALUES (
            NEW.user_id,
            NEW.id,
            NEW.name,
            'added',
            NULL,
            NEW.quantity,
            NEW.unit
        );

        RETURN NEW;

    ELSIF TG_OP = 'UPDATE' THEN

        IF OLD.quantity IS NOT DISTINCT FROM NEW.quantity THEN
            RETURN NEW;
        END IF;

        v_action := NULLIF(
            current_setting('app.stock_action', TRUE),
            ''
        );

        IF v_action IS NULL
           OR v_action NOT IN ('used', 'wasted', 'restored') THEN
            v_action := 'adjusted';
        END IF;

        INSERT INTO public.stock_histories (
            user_id,
            food_item_id,
            item_name,
            action,
            quantity_before,
            quantity_after,
            unit
        )
        VALUES (
            NEW.user_id,
            NEW.id,
            NEW.name,
            v_action,
            OLD.quantity,
            NEW.quantity,
            NEW.unit
        );

        RETURN NEW;

    ELSIF TG_OP = 'DELETE' THEN

        INSERT INTO public.stock_histories (
            user_id,
            food_item_id,
            item_name,
            action,
            quantity_before,
            quantity_after,
            unit
        )
        VALUES (
            OLD.user_id,
            OLD.id,
            OLD.name,
            'deleted',
            OLD.quantity,
            NULL,
            OLD.unit
        );

        RETURN OLD;

    END IF;

    RETURN NULL;
END;
$$;


CREATE TRIGGER trg_food_items_history_insert
AFTER INSERT ON public.food_items
FOR EACH ROW
EXECUTE FUNCTION public.log_food_item_history();

CREATE TRIGGER trg_food_items_history_update
AFTER UPDATE OF quantity ON public.food_items
FOR EACH ROW
WHEN (OLD.quantity IS DISTINCT FROM NEW.quantity)
EXECUTE FUNCTION public.log_food_item_history();

CREATE TRIGGER trg_food_items_history_delete
AFTER DELETE ON public.food_items
FOR EACH ROW
EXECUTE FUNCTION public.log_food_item_history();


-- =====================================================
-- 6. STOCK CHANGE FUNCTION (RPC)
-- =====================================================

CREATE OR REPLACE FUNCTION public.change_food_stock(
    p_food_item_id UUID,
    p_new_quantity NUMERIC,
    p_action TEXT
)
RETURNS VOID
LANGUAGE plpgsql
SECURITY INVOKER
SET search_path = ''
AS $$
DECLARE
    v_current_quantity NUMERIC(12,3);
BEGIN

    IF auth.uid() IS NULL THEN
        RAISE EXCEPTION 'Authentication required';
    END IF;

    IF p_new_quantity IS NULL OR p_new_quantity < 0 THEN
        RAISE EXCEPTION 'Invalid stock quantity';
    END IF;

    IF p_action IS NULL OR p_action NOT IN (
        'used',
        'wasted',
        'restored',
        'adjusted'
    ) THEN
        RAISE EXCEPTION 'Invalid stock action';
    END IF;

    SELECT fi.quantity
    INTO v_current_quantity
    FROM public.food_items AS fi
    WHERE fi.id = p_food_item_id
      AND fi.user_id = auth.uid()
    FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Food item not found';
    END IF;

    IF p_new_quantity = v_current_quantity THEN
        RAISE EXCEPTION 'Stock quantity has not changed';
    END IF;

    IF p_action IN ('used', 'wasted')
       AND p_new_quantity >= v_current_quantity THEN
        RAISE EXCEPTION 'Used or wasted quantity must decrease';
    END IF;

    IF p_action = 'restored'
       AND p_new_quantity <= v_current_quantity THEN
        RAISE EXCEPTION 'Restored quantity must increase';
    END IF;

    PERFORM set_config(
        'app.stock_action',
        p_action,
        TRUE
    );

    UPDATE public.food_items
    SET quantity = p_new_quantity
    WHERE id = p_food_item_id
      AND user_id = auth.uid();

END;
$$;


-- =====================================================
-- 7. ENABLE ROW LEVEL SECURITY
-- =====================================================

ALTER TABLE public.food_items
ENABLE ROW LEVEL SECURITY;

ALTER TABLE public.stock_histories
ENABLE ROW LEVEL SECURITY;


-- =====================================================
-- 8. FOOD ITEMS POLICIES
-- =====================================================

CREATE POLICY "Users can view their own food items"
ON public.food_items
FOR SELECT
TO authenticated
USING ((SELECT auth.uid()) = user_id);


CREATE POLICY "Users can insert their own food items"
ON public.food_items
FOR INSERT
TO authenticated
WITH CHECK ((SELECT auth.uid()) = user_id);


CREATE POLICY "Users can update their own food items"
ON public.food_items
FOR UPDATE
TO authenticated
USING ((SELECT auth.uid()) = user_id)
WITH CHECK ((SELECT auth.uid()) = user_id);


CREATE POLICY "Users can delete their own food items"
ON public.food_items
FOR DELETE
TO authenticated
USING ((SELECT auth.uid()) = user_id);


-- =====================================================
-- 9. STOCK HISTORY POLICIES
-- =====================================================

CREATE POLICY "Users can view their own stock histories"
ON public.stock_histories
FOR SELECT
TO authenticated
USING ((SELECT auth.uid()) = user_id);


-- =====================================================
-- 10. DATABASE PRIVILEGES
-- =====================================================

GRANT USAGE ON SCHEMA public TO authenticated;

REVOKE ALL ON public.food_items
FROM anon, authenticated;

GRANT SELECT, INSERT, UPDATE, DELETE
ON public.food_items
TO authenticated;


REVOKE ALL ON public.stock_histories
FROM anon, authenticated;

GRANT SELECT
ON public.stock_histories
TO authenticated;


REVOKE ALL ON FUNCTION public.change_food_stock(UUID, NUMERIC, TEXT)
FROM PUBLIC, anon;

GRANT EXECUTE
ON FUNCTION public.change_food_stock(UUID, NUMERIC, TEXT)
TO authenticated;
