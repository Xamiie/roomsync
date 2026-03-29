CREATE TABLE listing_images (
    id UUID PRIMARY KEY,
    listing_id UUID NOT NULL,
    image_url VARCHAR(1000) NOT NULL,
    display_order INTEGER NOT NULL,
    uploaded_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_listing_images_listings FOREIGN KEY (listing_id) REFERENCES listings (id)
);

CREATE INDEX idx_listing_images_listing_id ON listing_images (listing_id);
