-- public.fsctt definition

-- Drop table

-- DROP TABLE public.fsctt;

CREATE TABLE public.fsctt
(
    id         int8 GENERATED ALWAYS AS IDENTITY ( INCREMENT BY 1 MINVALUE 1 MAXVALUE 9223372036854775807 START 1 CACHE 1 NO CYCLE) NOT NULL,
    ctt        bytea                                                                                                                NOT NULL,
    metauuid   uuid                                                                                                                 NOT NULL,
    repotype   bpchar(1) NOT NULL,
    mtime      timestamptz                                                                                                          NOT NULL,
    ytbid      varchar(64)                                                                                                          NOT NULL,
    pathhash   int8                                                                                                                 NOT NULL,
    length     int8                                                                                                                 NOT NULL,
    chash      int8                                                                                                                 NOT NULL,
    pname      varchar(255)                                                                                                         NOT NULL,
    "name"     varchar(255)                                                                                                         NOT NULL,
    ext        varchar(32)                                                                                                          NOT NULL,
    extlower   varchar(32)                                                                                                          NOT NULL,
    ctthash    bytea                                                                                                                NOT NULL,
    "version"  int2 DEFAULT 0                                                                                                       NOT NULL,
    jctt       jsonb NULL,
    duration   int4 NULL,
    resolution varchar(20) NULL,
    pppath     varchar(1024)                                                                                                        NOT NULL,
    CONSTRAINT fscontent_pkey PRIMARY KEY (id),
    CONSTRAINT fsctt_repotype_check CHECK ((repotype = ANY (ARRAY['S'::bpchar, 'R'::bpchar])))
);
CREATE UNIQUE INDEX fsctt_metauuid_idx ON public.fsctt USING btree (metauuid);
CREATE INDEX fsctt_mtime_idx ON public.fsctt USING btree (mtime);


-- public.fsitem definition

-- Drop table

-- DROP TABLE public.fsitem;

CREATE TABLE public.fsitem
(
    id       int8 GENERATED ALWAYS AS IDENTITY ( INCREMENT BY 1 MINVALUE 1 MAXVALUE 9223372036854775807 START 1 CACHE 1 NO CYCLE) NOT NULL,
    metauuid uuid                                                                                                                 NOT NULL,
    repotype bpchar(1) NOT NULL,
    mtime    timestamptz                                                                                                          NOT NULL,
    length   int8                                                                                                                 NOT NULL,
    ytbid    varchar(64)                                                                                                          NOT NULL,
    pathhash int8                                                                                                                 NOT NULL,
    pname    varchar(255)                                                                                                         NOT NULL,
    "name"   varchar(255)                                                                                                         NOT NULL,
    ext      varchar(32)                                                                                                          NOT NULL,
    extlower varchar(32)                                                                                                          NOT NULL,
    chash    int8                                                                                                                 NOT NULL,
    ctthash  bytea NULL,
    pppath   varchar(1024)                                                                                                        NOT NULL,
    CONSTRAINT fsitem_pkey PRIMARY KEY (id),
    CONSTRAINT fsitem_repotype_check CHECK ((repotype = ANY (ARRAY['S'::bpchar, 'R'::bpchar]))),
    CONSTRAINT fsitem_unique UNIQUE (metauuid)
);
CREATE INDEX fsitem_repotype_idx ON public.fsitem USING btree (repotype);
CREATE INDEX fsitem_ytbid_idx ON public.fsitem USING btree (ytbid);
CREATE INDEX idx_fsitem_mtime_pathhash ON public.fsitem USING btree (mtime, pathhash);


-- public.v_mp4_metajson_a source

CREATE
OR REPLACE VIEW public.v_mp4_metajson_a
AS
SELECT m.pppath,
       m.pname,
       m.name     AS mp4_name,
       m.metauuid AS mp4_uuid,
       n.name     AS mj_name,
       n.metauuid AS mj_uuid
FROM fsitem m,
     fsitem n,
     v_ytbid_pname p
WHERE m.pname::text = n.pname::text AND m.ext::text = 'mp4'::text AND n.ext::text = 'json'::text AND n.name::text ~~ '%.meta.json'::text AND m.pname::text = p.pname::text AND p.downok = true;


-- public.v_mp4_metajson_b source

CREATE
OR REPLACE VIEW public.v_mp4_metajson_b
AS
SELECT n.pppath,
       n.pname,
       n.mp4_name,
       n.mp4_uuid,
       n.mj_name,
       n.mj_uuid,
       c.resolution,
       c.duration
FROM v_mp4_metajson_a n
         LEFT JOIN fsctt c ON n.mj_uuid = c.metauuid;


-- public.v_ytbid source

CREATE
OR REPLACE VIEW public.v_ytbid
AS
SELECT DISTINCT
ON (ytbid) lower ("left"(regexp_replace(ytbid::text, '[^A-Za-z0-9]'::text, ''::text, 'g'::text), 2)) AS pre,
    ytbid
FROM fsitem
ORDER BY ytbid;


-- public.v_ytbid_metajson source

CREATE
OR REPLACE VIEW public.v_ytbid_metajson
AS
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
FROM fsitem
WHERE name::text ~~ '%.meta.json'::text
ORDER BY ytbid, length DESC;


-- public.v_ytbid_mp4 source

CREATE
OR REPLACE VIEW public.v_ytbid_mp4
AS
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
FROM fsitem
WHERE ext::text = 'mp4'::text
ORDER BY ytbid, pname, length DESC;


-- public.v_ytbid_pname source

CREATE
OR REPLACE VIEW public.v_ytbid_pname
AS
SELECT DISTINCT
ON (pname) ytbid,
    pppath,
    pname,
    mtime,
    CASE
    WHEN pname::text ~~ '%\_ok-no%'::text THEN false
    ELSE true
END
AS downok,
    count(*) OVER (PARTITION BY pname) AS filecnt
   FROM fsitem
  WHERE 1 = 1
  ORDER BY pname, mtime;


-- public.v_ytbid_resultjson source

CREATE
OR REPLACE VIEW public.v_ytbid_resultjson
AS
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
FROM fsitem
WHERE ext::text = 'json'::text AND name::text ~~ '\_result\_%'::text
ORDER BY ytbid, length DESC;


-- public.v_ytbid_webp source

CREATE
OR REPLACE VIEW public.v_ytbid_webp
AS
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
FROM fsitem
WHERE ext::text = 'webp'::text
ORDER BY ytbid, pname, length DESC;
