--
-- PostgreSQL database dump
--

\restrict 0djYVF059MMUoan7cntoLjxCLBaqjE1mqlSukHw9XvNuXbkoVSFm9KH9skOECRV

-- Dumped from database version 17.11 (Debian 17.11-1.pgdg13+2)
-- Dumped by pg_dump version 17.12 (Ubuntu 17.12-1.pgdg24.04+1)

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: fsctt; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.fsctt (
    id bigint NOT NULL,
    ctt bytea NOT NULL,
    metauuid uuid NOT NULL,
    repotype character(1) NOT NULL,
    mtime timestamp with time zone NOT NULL,
    ytbid character varying(64) NOT NULL,
    pathhash bigint NOT NULL,
    length bigint NOT NULL,
    chash bigint NOT NULL,
    pname character varying(255) NOT NULL,
    name character varying(255) NOT NULL,
    ext character varying(32) NOT NULL,
    extlower character varying(32) NOT NULL,
    ctthash bytea NOT NULL,
    version smallint DEFAULT 0 NOT NULL,
    jctt jsonb,
    duration integer,
    resolution character varying(20),
    pppath character varying(1024) NOT NULL,
    update_time timestamp with time zone NOT NULL,
    CONSTRAINT fsctt_repotype_check CHECK ((repotype = ANY (ARRAY['S'::bpchar, 'R'::bpchar])))
);


--
-- Name: fsctt_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.fsctt ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.fsctt_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: fsitem; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.fsitem (
    id bigint NOT NULL,
    metauuid uuid NOT NULL,
    repotype character(1) NOT NULL,
    mtime timestamp with time zone NOT NULL,
    length bigint NOT NULL,
    ytbid character varying(64) NOT NULL,
    pathhash bigint NOT NULL,
    pname character varying(255) NOT NULL,
    name character varying(255) NOT NULL,
    ext character varying(32) NOT NULL,
    extlower character varying(32) NOT NULL,
    chash bigint NOT NULL,
    ctthash bytea,
    pppath character varying(1024) NOT NULL,
    update_time timestamp with time zone NOT NULL,
    CONSTRAINT fsitem_repotype_check CHECK ((repotype = ANY (ARRAY['S'::bpchar, 'R'::bpchar])))
);


--
-- Name: fsitem_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.fsitem ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.fsitem_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: fsyid_ta; Type: TABLE; Schema: public; Owner: -
--

CREATE UNLOGGED TABLE public.fsyid_ta (
    ytbid character varying(16) NOT NULL
);


--
-- Name: v_ext; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.v_ext AS
 SELECT ext,
    count(*) AS cnt
   FROM public.fsitem
  GROUP BY ext;


--
-- Name: v_month_cnt; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.v_month_cnt AS
 SELECT to_char(date_trunc('month'::text, mtime), 'YYYYMM'::text) AS month,
    count(*) AS cnt
   FROM public.fsitem
  GROUP BY (date_trunc('month'::text, mtime))
  ORDER BY (to_char(date_trunc('month'::text, mtime), 'YYYYMM'::text));


--
-- Name: v_pname; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.v_pname AS
 SELECT DISTINCT ON (pname) ytbid,
    pppath,
    pname,
    mtime,
        CASE
            WHEN ((pname)::text ~~ '%\_ok-yes\_%'::text) THEN true
            ELSE false
        END AS downok,
    count(*) OVER (PARTITION BY pname) AS filecnt
   FROM public.fsitem
  WHERE (1 = 1)
  ORDER BY pname, mtime;


--
-- Name: v_ytbid_pname; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.v_ytbid_pname AS
 SELECT ytbid,
    pppath,
    pname,
    mtime,
    downok,
    filecnt
   FROM public.v_pname;


--
-- Name: v_mp4_metajson_a; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.v_mp4_metajson_a AS
 SELECT m.ytbid,
    m.pppath,
    m.pname,
    m.name AS mp4_name,
    m.metauuid AS mp4_uuid,
    n.name AS mj_name,
    n.metauuid AS mj_uuid
   FROM public.fsitem m,
    public.fsitem n,
    public.v_ytbid_pname p
  WHERE (((m.pname)::text = (n.pname)::text) AND ((m.ext)::text = 'mp4'::text) AND ((n.ext)::text = 'json'::text) AND ((n.name)::text ~~ '%.meta.json'::text) AND ((m.pname)::text = (p.pname)::text) AND (p.downok = true));


--
-- Name: v_mp4_metajson_b; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.v_mp4_metajson_b AS
 SELECT m.id,
    m.metauuid,
    m.repotype,
    m.mtime,
    m.length,
    m.ytbid,
    m.pathhash,
    m.pname,
    m.name,
    m.ext,
    m.extlower,
    m.chash,
    m.ctthash,
    m.pppath,
    m.update_time,
    n.name AS mj_name,
    n.metauuid AS mj_uuid,
    n.ctt AS mj_ctt
   FROM public.fsitem m,
    public.fsctt n,
    public.fsyid_ta t
  WHERE (((m.ytbid)::text = (t.ytbid)::text) AND ((n.ytbid)::text = (t.ytbid)::text) AND ((m.ext)::text = 'mp4'::text) AND ((m.name)::text !~~ '\_%'::text) AND ((n.ext)::text = 'json'::text) AND ((n.name)::text ~~ '%.meta.json'::text) AND (n.ctt IS NOT NULL) AND ((m.pname)::text = (n.pname)::text) AND ((m.pppath)::text = (n.pppath)::text));


--
-- Name: v_mp4_metajson_more; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.v_mp4_metajson_more AS
 SELECT n.ytbid,
    n.pppath,
    n.pname,
    n.mp4_name,
    n.mp4_uuid,
    n.mj_name,
    n.mj_uuid,
    c.resolution,
    wh.width,
    wh.height,
    LEAST(wh.width, wh.height) AS resolution_min,
    c.duration
   FROM ((public.v_mp4_metajson_a n
     LEFT JOIN public.fsctt c ON ((n.mj_uuid = c.metauuid)))
     CROSS JOIN LATERAL ( SELECT
                CASE
                    WHEN ((c.resolution)::text ~~ '%x%'::text) THEN (split_part((c.resolution)::text, 'x'::text, 1))::integer
                    ELSE 0
                END AS width,
                CASE
                    WHEN ((c.resolution)::text ~~ '%x%'::text) THEN (split_part((c.resolution)::text, 'x'::text, 2))::integer
                    ELSE 0
                END AS height) wh);


--
-- Name: v_pname_no; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.v_pname_no AS
 SELECT ytbid,
    pppath,
    pname,
    mtime,
    downok,
    filecnt
   FROM public.v_pname
  WHERE (downok = false);


--
-- Name: v_pname_nook; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.v_pname_nook AS
 SELECT ytbid,
    pppath,
    pname,
    mtime,
    downok,
    filecnt
   FROM public.v_pname
  WHERE ((pname)::text !~~ '%\_ok-%'::text);


--
-- Name: v_pname_yes; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.v_pname_yes AS
 SELECT ytbid,
    pppath,
    pname,
    mtime,
    downok,
    filecnt
   FROM public.v_pname
  WHERE (downok = true);


--
-- Name: v_tmp_pname; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.v_tmp_pname AS
 SELECT ytbid,
    pppath,
    pname,
    mtime,
        CASE
            WHEN ((pname)::text ~~ '%_ok-no_%'::text) THEN false
            ELSE true
        END AS downok,
    count(*) OVER (PARTITION BY pname) AS filecnt
   FROM public.fsitem
  WHERE (1 = 1)
  ORDER BY pname, mtime;


--
-- Name: v_ytbid; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.v_ytbid AS
 SELECT DISTINCT ON (ytbid) lower("left"(regexp_replace((ytbid)::text, '[^A-Za-z]'::text, ''::text, 'g'::text), 2)) AS pre,
    ytbid
   FROM public.fsitem
  ORDER BY ytbid;


--
-- Name: v_ytbid_metajson; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.v_ytbid_metajson AS
 SELECT id,
    metauuid,
    repotype,
    mtime,
    length,
    ytbid,
    pathhash,
    pname,
    name,
    ext,
    extlower,
    chash,
    ctthash,
    pppath
   FROM public.fsitem
  WHERE ((name)::text ~~ '%.meta.json'::text)
  ORDER BY ytbid, length DESC;


--
-- Name: v_ytbid_mp4; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.v_ytbid_mp4 AS
 SELECT id,
    metauuid,
    repotype,
    mtime,
    length,
    ytbid,
    pathhash,
    pname,
    name,
    ext,
    extlower,
    chash,
    ctthash,
    pppath
   FROM public.fsitem
  WHERE ((ext)::text = 'mp4'::text)
  ORDER BY ytbid, pname, length DESC;


--
-- Name: v_ytbid_resultjson; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.v_ytbid_resultjson AS
 SELECT id,
    metauuid,
    repotype,
    mtime,
    length,
    ytbid,
    pathhash,
    pname,
    name,
    ext,
    extlower,
    chash,
    ctthash,
    pppath
   FROM public.fsitem
  WHERE (((ext)::text = 'json'::text) AND ((name)::text ~~ '\_result\_%'::text))
  ORDER BY ytbid, length DESC;


--
-- Name: v_ytbid_webp; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.v_ytbid_webp AS
 SELECT id,
    metauuid,
    repotype,
    mtime,
    length,
    ytbid,
    pathhash,
    pname,
    name,
    ext,
    extlower,
    chash,
    ctthash,
    pppath
   FROM public.fsitem
  WHERE ((ext)::text = 'webp'::text)
  ORDER BY ytbid, pname, length DESC;


--
-- Name: fsctt fscontent_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.fsctt
    ADD CONSTRAINT fscontent_pkey PRIMARY KEY (id);


--
-- Name: fsitem fsitem_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.fsitem
    ADD CONSTRAINT fsitem_pkey PRIMARY KEY (id);


--
-- Name: fsitem fsitem_unique; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.fsitem
    ADD CONSTRAINT fsitem_unique UNIQUE (metauuid);


--
-- Name: fsyid_ta fsyid_ta_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.fsyid_ta
    ADD CONSTRAINT fsyid_ta_pkey PRIMARY KEY (ytbid);


--
-- Name: fsctt_metauuid_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX fsctt_metauuid_idx ON public.fsctt USING btree (metauuid);


--
-- Name: fsctt_mtime_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX fsctt_mtime_idx ON public.fsctt USING btree (mtime);


--
-- Name: fsctt_update_time_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX fsctt_update_time_idx ON public.fsctt USING btree (update_time);


--
-- Name: fsctt_ytbid_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX fsctt_ytbid_idx ON public.fsctt USING btree (ytbid);


--
-- Name: fsitem_ext_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX fsitem_ext_idx ON public.fsitem USING btree (ext);


--
-- Name: fsitem_length_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX fsitem_length_idx ON public.fsitem USING btree (length);


--
-- Name: fsitem_mtime_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX fsitem_mtime_idx ON public.fsitem USING btree (mtime);


--
-- Name: fsitem_pathhash_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX fsitem_pathhash_idx ON public.fsitem USING btree (pathhash);


--
-- Name: fsitem_repotype_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX fsitem_repotype_idx ON public.fsitem USING btree (repotype);


--
-- Name: fsitem_update_time_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX fsitem_update_time_idx ON public.fsitem USING btree (update_time);


--
-- Name: fsitem_ytbid_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX fsitem_ytbid_idx ON public.fsitem USING btree (ytbid);


--
-- Name: idx_fsitem_mtime_pathhash; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_fsitem_mtime_pathhash ON public.fsitem USING btree (mtime, pathhash);


--
-- PostgreSQL database dump complete
--

\unrestrict 0djYVF059MMUoan7cntoLjxCLBaqjE1mqlSukHw9XvNuXbkoVSFm9KH9skOECRV

