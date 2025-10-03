CREATE TABLE IF NOT EXISTS product (
    id SERIAL PRIMARY KEY,
    description TEXT NOT NULL,
    price DECIMAL(10, 2) CHECK (price >= 0) NOT NULL,
    quantity INT CHECK (quantity >= 0) NOT NULL,
    category VARCHAR(255) NOT NULL,
    CONSTRAINT price_check CHECK (price >= 0),
    CONSTRAINT quantity_check CHECK (quantity >= 0)
);
SELECT*FROM product;
CREATE TABLE IF NOT EXISTS customer (
    id SERIAL PRIMARY KEY,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    phone VARCHAR(15),
    email VARCHAR(255) UNIQUE NOT NULL
);

CREATE TABLE IF NOT EXISTS order_status (
    id SERIAL PRIMARY KEY,
    status_name VARCHAR(255) NOT NULL
);


CREATE TABLE IF NOT EXISTS orders (
    id SERIAL PRIMARY KEY,
    product_id INT NOT NULL,
    customer_id INT NOT NULL,
    order_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    quantity INT CHECK (quantity > 0) NOT NULL,
    status_id INT NOT NULL,
    CONSTRAINT fk_product FOREIGN KEY (product_id) REFERENCES product(id) ON DELETE CASCADE,
    CONSTRAINT fk_customer FOREIGN KEY (customer_id) REFERENCES customer(id) ON DELETE CASCADE,
    CONSTRAINT fk_status FOREIGN KEY (status_id) REFERENCES order_status(id) ON DELETE CASCADE,
    CONSTRAINT quantity_check CHECK (quantity > 0)
);

CREATE INDEX IF NOT EXISTS idx_product_id ON "orders" (product_id);
CREATE INDEX IF NOT EXISTS idx_customer_id ON "orders" (customer_id);
CREATE INDEX IF NOT EXISTS idx_order_date ON "orders" (order_date);

COMMENT ON TABLE product IS 'Таблица товаров';
COMMENT ON COLUMN product.id IS 'Идентификатор товара';
COMMENT ON COLUMN product.description IS 'Описание товара';
COMMENT ON COLUMN product.price IS 'Цена товара';
COMMENT ON COLUMN product.quantity IS 'Количество товара';
COMMENT ON COLUMN product.category IS 'Категория товара';

COMMENT ON TABLE customer IS 'Таблица клиентов';
COMMENT ON COLUMN customer.id IS 'Идентификатор клиента';
COMMENT ON COLUMN customer.first_name IS 'Имя клиента';
COMMENT ON COLUMN customer.last_name IS 'Фамилия клиента';
COMMENT ON COLUMN customer.phone IS 'Телефон клиента';
COMMENT ON COLUMN customer.email IS 'Email клиента';

COMMENT ON TABLE order_status IS 'Таблица статусов заказов';
COMMENT ON COLUMN order_status.id IS 'Идентификатор статуса заказа';
COMMENT ON COLUMN order_status.status_name IS 'Название статуса заказа';

COMMENT ON TABLE "orders" IS 'Таблица заказов';
COMMENT ON COLUMN "orders".id IS 'Идентификатор заказа';
COMMENT ON COLUMN "orders".product_id IS 'Идентификатор товара в заказе';
COMMENT ON COLUMN "orders".customer_id IS 'Идентификатор клиента';
COMMENT ON COLUMN "orders".order_date IS 'Дата и время заказа';
COMMENT ON COLUMN "orders".quantity IS 'Количество товара в заказе';
COMMENT ON COLUMN "orders".status_id IS 'Статус заказа';