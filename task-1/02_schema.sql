CREATE TABLE IF NOT EXISTS public."order"
(
    id integer NOT NULL,
    book_id integer NOT NULL,
    customer_id integer NOT NULL,
    request_id integer NOT NULL,
    cost numeric(10,2) NOT NULL,
    date date NOT NULL,
    status text COLLATE pg_catalog."default" NOT NULL,
    CONSTRAINT order_pkey PRIMARY KEY (id),
    CONSTRAINT order_status_check CHECK (status = ANY (ARRAY['NEW'::text, 'COMPLETED'::text, 'CANCELED'::text]))
);