CREATE TABLE IF NOT EXISTS public.book
(
    id integer NOT NULL,
    name text COLLATE pg_catalog."default" NOT NULL,
    author text COLLATE pg_catalog."default" NOT NULL,
    publication_date date,
    genre text COLLATE pg_catalog."default" NOT NULL,
    rating numeric(2,1) NOT NULL,
    cost numeric(10,2) NOT NULL,
    ebook boolean NOT NULL,
    status text COLLATE pg_catalog."default" NOT NULL,
    description text COLLATE pg_catalog."default" NOT NULL,
    arrival_date date,
    CONSTRAINT book_pkey PRIMARY KEY (id),
    CONSTRAINT book_arrival_date_check CHECK (status <> 'AVAILABLE'::text OR arrival_date IS NOT NULL) NOT VALID,
    CONSTRAINT book_cost_check CHECK (cost >= 0::numeric) NOT VALID,
    CONSTRAINT book_rating_check CHECK (rating >= 0::numeric AND rating <= 5::numeric) NOT VALID,
    CONSTRAINT book_status_check CHECK (status = ANY (ARRAY['AVAILABLE'::text, 'NOT_AVAILABLE'::text])) NOT VALID
);
