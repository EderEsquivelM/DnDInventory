DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'dnd_app')
       AND to_regclass('public.audit_logs') IS NOT NULL THEN
        REVOKE UPDATE, DELETE ON TABLE public.audit_logs FROM dnd_app;
    END IF;
END
$$;