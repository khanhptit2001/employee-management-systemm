--
-- Name: submit_attachments; Type: TABLE; Schema: public
--
CREATE TABLE public.submit_attachments (
    id uuid NOT NULL,
    created_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    file_key character varying(500) NOT NULL,
    file_name character varying(255) NOT NULL,
    file_type character varying(100) NOT NULL,
    file_size bigint NOT NULL,
    submit_id uuid NOT NULL
);

--
-- CONSTRAINTS & PRIMARY KEYS
--
ALTER TABLE ONLY public.submit_attachments ADD CONSTRAINT submit_attachments_pkey PRIMARY KEY (id);

--
-- FOREIGN KEYS
--
ALTER TABLE ONLY public.submit_attachments
    ADD CONSTRAINT fk_submit_attachments_daily_submits
    FOREIGN KEY (submit_id) REFERENCES public.daily_submits(id);
