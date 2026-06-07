--
-- PostgreSQL database dump
--

\restrict qruXj8v6hqZ4Ghn936dAvdubA7TqQluxiddiDpgCceiYyC7aChiBgwAEy6jQwwC

-- Dumped from database version 16.11
-- Dumped by pg_dump version 16.11

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Name: update_rental_timestamp(); Type: FUNCTION; Schema: public; Owner: duban
--

CREATE FUNCTION public.update_rental_timestamp() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
BEGIN
    NEW.fecha_actualizacion = NOW();
    RETURN NEW;
END;
$$;


ALTER FUNCTION public.update_rental_timestamp() OWNER TO duban;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: detalleservicio; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.detalleservicio (
    id_servicio integer NOT NULL,
    id_accesorio integer NOT NULL,
    cantidad integer NOT NULL,
    precio_unitario integer NOT NULL
);


ALTER TABLE public.detalleservicio OWNER TO duban;

--
-- Name: domicilio; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.domicilio (
    id_domicilio integer NOT NULL,
    id_servicio integer,
    direccion character varying(255) NOT NULL,
    fecha_entrega timestamp without time zone,
    estado character varying(50) DEFAULT 'Pendiente'::character varying,
    fecha_creacion timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    creado_por integer
);


ALTER TABLE public.domicilio OWNER TO duban;

--
-- Name: domicilio_id_domicilio_seq; Type: SEQUENCE; Schema: public; Owner: duban
--

CREATE SEQUENCE public.domicilio_id_domicilio_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.domicilio_id_domicilio_seq OWNER TO duban;

--
-- Name: domicilio_id_domicilio_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: duban
--

ALTER SEQUENCE public.domicilio_id_domicilio_seq OWNED BY public.domicilio.id_domicilio;


--
-- Name: factura; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.factura (
    id_factura integer NOT NULL,
    id_servicio integer,
    fecha_emision timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    metodo_pago character varying(50) NOT NULL,
    id_promocion integer,
    total numeric(12,2) NOT NULL,
    estado character varying(20) DEFAULT 'Pagada'::character varying,
    fecha_creacion timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.factura OWNER TO duban;

--
-- Name: factura_id_factura_seq; Type: SEQUENCE; Schema: public; Owner: duban
--

CREATE SEQUENCE public.factura_id_factura_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.factura_id_factura_seq OWNER TO duban;

--
-- Name: factura_id_factura_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: duban
--

ALTER SEQUENCE public.factura_id_factura_seq OWNED BY public.factura.id_factura;


--
-- Name: servicio; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.servicio (
    id_servicio integer NOT NULL,
    id_usuario_cliente integer NOT NULL,
    id_empleado integer NOT NULL,
    id_bicicleta integer NOT NULL,
    tipo_servicio character varying(50) NOT NULL,
    descripcion text,
    fecha_inicio timestamp without time zone DEFAULT now() NOT NULL,
    fecha_fin timestamp without time zone,
    estado character varying(20) DEFAULT 'Activo'::character varying,
    id_precio_tarifa integer NOT NULL,
    id_promocion integer,
    id_reserva integer,
    fecha_creacion timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    creado_por integer,
    actualizado_por integer
);


ALTER TABLE public.servicio OWNER TO duban;

--
-- Name: servicio_id_servicio_seq; Type: SEQUENCE; Schema: public; Owner: duban
--

CREATE SEQUENCE public.servicio_id_servicio_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.servicio_id_servicio_seq OWNER TO duban;

--
-- Name: servicio_id_servicio_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: duban
--

ALTER SEQUENCE public.servicio_id_servicio_seq OWNED BY public.servicio.id_servicio;


--
-- Name: domicilio id_domicilio; Type: DEFAULT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.domicilio ALTER COLUMN id_domicilio SET DEFAULT nextval('public.domicilio_id_domicilio_seq'::regclass);


--
-- Name: factura id_factura; Type: DEFAULT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.factura ALTER COLUMN id_factura SET DEFAULT nextval('public.factura_id_factura_seq'::regclass);


--
-- Name: servicio id_servicio; Type: DEFAULT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.servicio ALTER COLUMN id_servicio SET DEFAULT nextval('public.servicio_id_servicio_seq'::regclass);


--
-- Data for Name: detalleservicio; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.detalleservicio (id_servicio, id_accesorio, cantidad, precio_unitario) FROM stdin;
\.


--
-- Data for Name: domicilio; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.domicilio (id_domicilio, id_servicio, direccion, fecha_entrega, estado, fecha_creacion, fecha_actualizacion, creado_por) FROM stdin;
\.


--
-- Data for Name: factura; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.factura (id_factura, id_servicio, fecha_emision, metodo_pago, id_promocion, total, estado, fecha_creacion) FROM stdin;
\.


--
-- Data for Name: servicio; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.servicio (id_servicio, id_usuario_cliente, id_empleado, id_bicicleta, tipo_servicio, descripcion, fecha_inicio, fecha_fin, estado, id_precio_tarifa, id_promocion, id_reserva, fecha_creacion, fecha_actualizacion, creado_por, actualizado_por) FROM stdin;
1	1	1	1	Alquiler	\N	2026-06-05 02:02:37.957102	\N	Activo	1	\N	\N	2026-06-05 02:02:38.050316	2026-06-05 02:02:38.050316	\N	\N
\.


--
-- Name: domicilio_id_domicilio_seq; Type: SEQUENCE SET; Schema: public; Owner: duban
--

SELECT pg_catalog.setval('public.domicilio_id_domicilio_seq', 1, false);


--
-- Name: factura_id_factura_seq; Type: SEQUENCE SET; Schema: public; Owner: duban
--

SELECT pg_catalog.setval('public.factura_id_factura_seq', 1, false);


--
-- Name: servicio_id_servicio_seq; Type: SEQUENCE SET; Schema: public; Owner: duban
--

SELECT pg_catalog.setval('public.servicio_id_servicio_seq', 1, true);


--
-- Name: detalleservicio detalleservicio_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.detalleservicio
    ADD CONSTRAINT detalleservicio_pkey PRIMARY KEY (id_servicio, id_accesorio);


--
-- Name: domicilio domicilio_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.domicilio
    ADD CONSTRAINT domicilio_pkey PRIMARY KEY (id_domicilio);


--
-- Name: factura factura_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.factura
    ADD CONSTRAINT factura_pkey PRIMARY KEY (id_factura);


--
-- Name: servicio servicio_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.servicio
    ADD CONSTRAINT servicio_pkey PRIMARY KEY (id_servicio);


--
-- Name: domicilio trg_actualizar_fecha_domicilio; Type: TRIGGER; Schema: public; Owner: duban
--

CREATE TRIGGER trg_actualizar_fecha_domicilio BEFORE UPDATE ON public.domicilio FOR EACH ROW EXECUTE FUNCTION public.update_rental_timestamp();


--
-- Name: servicio trg_actualizar_fecha_servicio; Type: TRIGGER; Schema: public; Owner: duban
--

CREATE TRIGGER trg_actualizar_fecha_servicio BEFORE UPDATE ON public.servicio FOR EACH ROW EXECUTE FUNCTION public.update_rental_timestamp();


--
-- Name: detalleservicio detalleservicio_id_servicio_fkey; Type: FK CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.detalleservicio
    ADD CONSTRAINT detalleservicio_id_servicio_fkey FOREIGN KEY (id_servicio) REFERENCES public.servicio(id_servicio) ON DELETE CASCADE;


--
-- Name: domicilio domicilio_id_servicio_fkey; Type: FK CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.domicilio
    ADD CONSTRAINT domicilio_id_servicio_fkey FOREIGN KEY (id_servicio) REFERENCES public.servicio(id_servicio) ON DELETE CASCADE;


--
-- Name: factura factura_id_servicio_fkey; Type: FK CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.factura
    ADD CONSTRAINT factura_id_servicio_fkey FOREIGN KEY (id_servicio) REFERENCES public.servicio(id_servicio) ON DELETE CASCADE;


--
-- PostgreSQL database dump complete
--

\unrestrict qruXj8v6hqZ4Ghn936dAvdubA7TqQluxiddiDpgCceiYyC7aChiBgwAEy6jQwwC

