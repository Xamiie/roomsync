CREATE TABLE listing_amenities (
    listing_id UUID NOT NULL,
    amenity VARCHAR(60) NOT NULL,
    PRIMARY KEY (listing_id, amenity),
    CONSTRAINT fk_listing_amenities_listings FOREIGN KEY (listing_id) REFERENCES listings (id)
);

CREATE INDEX idx_listing_amenities_listing_id ON listing_amenities (listing_id);
