
-- =====================================================
-- CEK-DAPUR
-- Migration 002: Food Image Storage
-- =====================================================

BEGIN;

-- 1. ADD IMAGE PATH COLUMNS

ALTER TABLE public.food_items
ADD COLUMN image_path TEXT;

ALTER TABLE public.stock_histories
ADD COLUMN item_image_path TEXT;


-- 2. CREATE PRIVATE STORAGE BUCKET

INSERT INTO storage.buckets (
    id,
    name,
    public,
    file_size_limit,
    allowed_mime_types
)
VALUES (
    'food-images',
    'food-images',
    FALSE,
    5242880,
    ARRAY['image/jpeg', 'image/png', 'image/webp']
)
ON CONFLICT (id) DO NOTHING;


-- 3. STORAGE SELECT POLICY

CREATE POLICY "Users can view their own food images"
ON storage.objects
FOR SELECT
TO authenticated
USING (
    bucket_id = 'food-images'
    AND (storage.foldername(name))[1] =
        (SELECT auth.uid())::TEXT
);


-- 4. STORAGE INSERT POLICY

CREATE POLICY "Users can upload their own food images"
ON storage.objects
FOR INSERT
TO authenticated
WITH CHECK (
    bucket_id = 'food-images'
    AND (storage.foldername(name))[1] =
        (SELECT auth.uid())::TEXT
);


-- 5. STORAGE UPDATE POLICY

CREATE POLICY "Users can update their own food images"
ON storage.objects
FOR UPDATE
TO authenticated
USING (
    bucket_id = 'food-images'
    AND (storage.foldername(name))[1] =
        (SELECT auth.uid())::TEXT
)
WITH CHECK (
    bucket_id = 'food-images'
    AND (storage.foldername(name))[1] =
        (SELECT auth.uid())::TEXT
);


-- 6. STORAGE DELETE POLICY

CREATE POLICY "Users can delete their own food images"
ON storage.objects
FOR DELETE
TO authenticated
USING (
    bucket_id = 'food-images'
    AND (storage.foldername(name))[1] =
        (SELECT auth.uid())::TEXT
);


-- 7. UPDATE HISTORY TRIGGER FUNCTION
-- Store the image path as a snapshot in stock histories.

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
            item_image_path,
            action,
            quantity_before,
            quantity_after,
            unit
        )
        VALUES (
            NEW.user_id,
            NEW.id,
            NEW.name,
            NEW.image_path,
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
            item_image_path,
            action,
            quantity_before,
            quantity_after,
            unit
        )
        VALUES (
            NEW.user_id,
            NEW.id,
            NEW.name,
            NEW.image_path,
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
            item_image_path,
            action,
            quantity_before,
            quantity_after,
            unit
        )
        VALUES (
            OLD.user_id,
            OLD.id,
            OLD.name,
            OLD.image_path,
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

COMMIT;
