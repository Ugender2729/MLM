-- Fix product images with reliable URLs
-- This script updates existing products with proper image URLs that won't break

-- Update Watch product
UPDATE products 
SET image_url = 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400&h=400&fit=crop&crop=center&auto=format&q=80'
WHERE name = 'Watch' AND id = 1;

-- Update Camelq Cap
UPDATE products 
SET image_url = 'https://images.unsplash.com/photo-1588850561407-ed78c282e89b?w=400&h=400&fit=crop&crop=center&auto=format&q=80'
WHERE name = 'Camelq Cap' AND id = 6;

-- Update Camelq Bag
UPDATE products 
SET image_url = 'https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=400&h=400&fit=crop&crop=center&auto=format&q=80'
WHERE name = 'Camelq Bag' AND id = 8;

-- Update Camelq Diary
UPDATE products 
SET image_url = 'https://images.unsplash.com/photo-1481627834876-b7833e8f5570?w=400&h=400&fit=crop&crop=center&auto=format&q=80'
WHERE name = 'Camelq Diary' AND id = 10;

-- Update any other products with broken Railway URLs
UPDATE products 
SET image_url = 'https://images.unsplash.com/photo-1560472354-b33ff0c44a43?w=400&h=400&fit=crop&crop=center&auto=format&q=80'
WHERE image_url LIKE '/api/products/image/%' 
   OR image_url LIKE '/uploads/%'
   OR image_url IS NULL
   OR image_url = '';

-- Verify the updates
SELECT id, name, image_url FROM products WHERE is_active = 1;
