CREATE TABLE listing_views (
    id UUID PRIMARY KEY,
    listing_id UUID NOT NULL,
    viewer_id UUID NOT NULL,
    viewed_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_listing_views_listings FOREIGN KEY (listing_id) REFERENCES listings (id),
    CONSTRAINT fk_listing_views_users FOREIGN KEY (viewer_id) REFERENCES users (id)
);

CREATE INDEX idx_listing_views_listing_id ON listing_views (listing_id);
