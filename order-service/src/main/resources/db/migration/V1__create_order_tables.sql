CREATE TABLE orders (
    id UUID PRIMARY KEY,
    customer_user_id UUID NOT NULL,
    restaurant_id UUID NOT NULL,
    restaurant_owner_user_id UUID NOT NULL,
    delivery_partner_user_id UUID,
    status VARCHAR(30) NOT NULL,
    delivery_status VARCHAR(30) NOT NULL DEFAULT 'UNASSIGNED',
    total_cents BIGINT NOT NULL,
    delivery_latitude DOUBLE PRECISION,
    delivery_longitude DOUBLE PRECISION,
    delivery_location_updated_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_orders_customer_user_id ON orders (customer_user_id);
CREATE INDEX idx_orders_restaurant_owner_user_id ON orders (restaurant_owner_user_id);
CREATE INDEX idx_orders_delivery_partner_user_id ON orders (delivery_partner_user_id);
CREATE INDEX idx_orders_restaurant_id ON orders (restaurant_id);
CREATE INDEX idx_orders_status_delivery_partner ON orders (status, delivery_partner_user_id);
CREATE INDEX idx_orders_created_at ON orders (created_at);

CREATE TABLE order_items (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    menu_item_id UUID NOT NULL,
    name_snapshot VARCHAR(160) NOT NULL,
    price_cents_snapshot BIGINT NOT NULL,
    quantity INTEGER NOT NULL
);

CREATE INDEX idx_order_items_order_id ON order_items (order_id);
