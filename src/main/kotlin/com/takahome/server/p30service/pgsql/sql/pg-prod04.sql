-- public.fsctt definition

-- Drop table

-- DROP TABLE public.fsctt;

CREATE TABLE public.fsctt (
                              id int8 GENERATED ALWAYS AS IDENTITY( INCREMENT BY 1 MINVALUE 1 MAXVALUE 9223372036854775807 START 1 CACHE 1 NO CYCLE) NOT NULL,
                              ctt bytea NOT NULL,
                              metauuid uuid NOT NULL,
                              repotype bpchar(1) NOT NULL,
                              mtime timestamptz NOT NULL,
                              ytbid varchar(64) NOT NULL,
                              pathhash int8 NOT NULL,
                              length int8 NOT NULL,
                              chash int8 NOT NULL,
                              pname varchar(255) NOT NULL,
                              "name" varchar(255) NOT NULL,
                              ext varchar(32) NOT NULL,
                              extlower varchar(32) NOT NULL,
                              ctthash bytea NOT NULL,
                              "version" int2 DEFAULT 0 NOT NULL,
                              jctt jsonb NULL,
                              duration int4 NULL,
                              resolution varchar(20) NULL,
                              pppath varchar(1024) NOT NULL,
                              update_time timestamptz NOT NULL,
                              CONSTRAINT fscontent_pkey PRIMARY KEY (id),
                              CONSTRAINT fsctt_repotype_check CHECK ((repotype = ANY (ARRAY['S'::bpchar, 'R'::bpchar])))
);
CREATE UNIQUE INDEX fsctt_metauuid_idx ON public.fsctt USING btree (metauuid);
CREATE INDEX fsctt_mtime_idx ON public.fsctt USING btree (mtime);
CREATE INDEX fsctt_update_time_idx ON public.fsctt USING btree (update_time);
CREATE INDEX fsctt_ytbid_idx ON public.fsctt USING btree (ytbid);


-- public.fsitem definition

-- Drop table

-- DROP TABLE public.fsitem;

CREATE TABLE public.fsitem (
                               id int8 GENERATED ALWAYS AS IDENTITY( INCREMENT BY 1 MINVALUE 1 MAXVALUE 9223372036854775807 START 1 CACHE 1 NO CYCLE) NOT NULL,
                               metauuid uuid NOT NULL,
                               repotype bpchar(1) NOT NULL,
                               mtime timestamptz NOT NULL,
                               length int8 NOT NULL,
                               ytbid varchar(64) NOT NULL,
                               pathhash int8 NOT NULL,
                               pname varchar(255) NOT NULL,
                               "name" varchar(255) NOT NULL,
                               ext varchar(32) NOT NULL,
                               extlower varchar(32) NOT NULL,
                               chash int8 NOT NULL,
                               ctthash bytea NULL,
                               pppath varchar(1024) NOT NULL,
                               update_time timestamptz NOT NULL,
                               CONSTRAINT fsitem_pkey PRIMARY KEY (id),
                               CONSTRAINT fsitem_repotype_check CHECK ((repotype = ANY (ARRAY['S'::bpchar, 'R'::bpchar]))),
                               CONSTRAINT fsitem_unique UNIQUE (metauuid)
);
CREATE INDEX fsitem_ext_idx ON public.fsitem USING btree (ext);
CREATE INDEX fsitem_length_idx ON public.fsitem USING btree (length);
CREATE INDEX fsitem_mtime_idx ON public.fsitem USING btree (mtime);
CREATE INDEX fsitem_pathhash_idx ON public.fsitem USING btree (pathhash);
CREATE INDEX fsitem_repotype_idx ON public.fsitem USING btree (repotype);
CREATE INDEX fsitem_update_time_idx ON public.fsitem USING btree (update_time);
CREATE INDEX fsitem_ytbid_idx ON public.fsitem USING btree (ytbid);
CREATE INDEX idx_fsitem_mtime_pathhash ON public.fsitem USING btree (mtime, pathhash);


-- public.fsyid_ta definition

-- Drop table

-- DROP TABLE public.fsyid_ta;

CREATE UNLOGGED TABLE public.fsyid_ta (
	ytbid varchar(16) NOT NULL,
	CONSTRAINT fsyid_ta_pkey PRIMARY KEY (ytbid)
);


-- public.v_ext source

CREATE OR REPLACE VIEW public.v_ext
AS SELECT ext,
          count(*) AS cnt
   FROM fsitem
   GROUP BY ext;


-- public.v_month_cnt source

CREATE OR REPLACE VIEW public.v_month_cnt
AS SELECT to_char(date_trunc('month'::text, mtime), 'YYYYMM'::text) AS month,
    count(*) AS cnt
   FROM fsitem
   GROUP BY (date_trunc('month'::text, mtime))
   ORDER BY (to_char(date_trunc('month'::text, mtime), 'YYYYMM'::text));


-- public.v_mp4_metajson_a source

CREATE OR REPLACE VIEW public.v_mp4_metajson_a
AS SELECT m.ytbid,
          m.pppath,
          m.pname,
          m.name AS mp4_name,
          m.metauuid AS mp4_uuid,
          n.name AS mj_name,
          n.metauuid AS mj_uuid
   FROM fsitem m,
        fsitem n,
        v_ytbid_pname p
   WHERE m.pname::text = n.pname::text AND m.ext::text = 'mp4'::text AND n.ext::text = 'json'::text AND n.name::text ~~ '%.meta.json'::text AND m.pname::text = p.pname::text AND p.downok = true;


-- public.v_mp4_metajson_b source

CREATE OR REPLACE VIEW public.v_mp4_metajson_b
AS SELECT m.id,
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
   FROM fsitem m,
        fsctt n,
        fsyid_ta t
   WHERE m.ytbid::text = t.ytbid::text AND n.ytbid::text = t.ytbid::text AND m.ext::text = 'mp4'::text AND m.name::text !~~ '\_%'::text AND n.ext::text = 'json'::text AND n.name::text ~~ '%.meta.json'::text AND n.ctt IS NOT NULL AND m.pname::text = n.pname::text AND m.pppath::text = n.pppath::text;


-- public.v_mp4_metajson_more source

CREATE OR REPLACE VIEW public.v_mp4_metajson_more
AS SELECT n.ytbid,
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
   FROM v_mp4_metajson_a n
            LEFT JOIN fsctt c ON n.mj_uuid = c.metauuid
            CROSS JOIN LATERAL ( SELECT
                                     CASE
                                         WHEN c.resolution::text ~~ '%x%'::text THEN split_part(c.resolution::text, 'x'::text, 1)::integer
              ELSE 0
END AS width,
                CASE
                    WHEN c.resolution::text ~~ '%x%'::text THEN split_part(c.resolution::text, 'x'::text, 2)::integer
                    ELSE 0
END AS height) wh;


-- public.v_pname source

CREATE OR REPLACE VIEW public.v_pname
AS SELECT DISTINCT ON (pname) ytbid,
    pppath,
    pname,
    mtime,
    CASE
    WHEN pname::text ~~ '%\_ok-yes\_%'::text THEN true
    ELSE false
END AS downok,
    count(*) OVER (PARTITION BY pname) AS filecnt
   FROM fsitem
  WHERE 1 = 1
  ORDER BY pname, mtime;


-- public.v_pname_no source

CREATE OR REPLACE VIEW public.v_pname_no
AS SELECT ytbid,
          pppath,
          pname,
          mtime,
          downok,
          filecnt
   FROM v_pname
   WHERE downok = false;


-- public.v_pname_nook source

CREATE OR REPLACE VIEW public.v_pname_nook
AS SELECT ytbid,
          pppath,
          pname,
          mtime,
          downok,
          filecnt
   FROM v_pname
   WHERE pname::text !~~ '%\_ok-%'::text;


-- public.v_pname_yes source

CREATE OR REPLACE VIEW public.v_pname_yes
AS SELECT ytbid,
          pppath,
          pname,
          mtime,
          downok,
          filecnt
   FROM v_pname
   WHERE downok = true;


-- public.v_tmp_pname source

CREATE OR REPLACE VIEW public.v_tmp_pname
AS SELECT ytbid,
          pppath,
          pname,
          mtime,
          CASE
              WHEN pname::text ~~ '%_ok-no_%'::text THEN false
              ELSE true
                     END AS downok,
          count(*) OVER (PARTITION BY pname) AS filecnt
   FROM fsitem
   WHERE 1 = 1
   ORDER BY pname, mtime;


-- public.v_ytbid source

CREATE OR REPLACE VIEW public.v_ytbid
AS SELECT DISTINCT ON (ytbid) lower("left"(regexp_replace(ytbid::text, '[^A-Za-z]'::text, ''::text, 'g'::text), 2)) AS pre,
    ytbid
   FROM fsitem
   ORDER BY ytbid;


-- public.v_ytbid_metajson source

CREATE OR REPLACE VIEW public.v_ytbid_metajson
AS SELECT id,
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

CREATE OR REPLACE VIEW public.v_ytbid_mp4
AS SELECT id,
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

CREATE OR REPLACE VIEW public.v_ytbid_pname
AS SELECT ytbid,
          pppath,
          pname,
          mtime,
          downok,
          filecnt
   FROM v_pname;


-- public.v_ytbid_resultjson source

CREATE OR REPLACE VIEW public.v_ytbid_resultjson
AS SELECT id,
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

CREATE OR REPLACE VIEW public.v_ytbid_webp
AS SELECT id,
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