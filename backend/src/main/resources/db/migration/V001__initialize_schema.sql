-- The provisioner owns the existing schema. Verify the migration context only.
DO $$
BEGIN
    IF current_database() <> 'dvm_os_dev' OR current_user <> 'dvm_migrator'
       OR current_schema() IS DISTINCT FROM 'dvm' THEN
        RAISE EXCEPTION 'Unexpected migration context';
    END IF;
END
$$;
