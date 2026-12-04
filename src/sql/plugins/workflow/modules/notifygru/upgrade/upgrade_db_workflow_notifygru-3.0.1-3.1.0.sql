-- liquibase formatted sql
-- changeset workflow-notifygru:upgrade_db_workflow_notifygru-3.0.1-3.1.0-single-alter.sql dbms:mariadb,mysql
-- preconditions onFail:MARK_RAN onError:WARN
-- precondition-sql-check expectedResult:1 SELECT CASE WHEN COUNT(*) > 0 THEN 1 ELSE 0 END FROM information_schema.columns WHERE table_schema = database() AND table_name = 'workflow_task_notify_gru_history' AND column_name IN ('status_text_guichet', 'sender_name_guichet', 'subject_guichet', 'status_text_agent', 'subject_email', 'sender_name_email', 'recipients_cc_email', 'recipients_cci_email', 'email_broadcast', 'sender_name_broadcast', 'subject_broadcast', 'recipients_cc_broadcast', 'recipients_cci_broadcast') AND UPPER(data_type) IN ('VARCHAR', 'CHAR', 'CHARACTER VARYING', 'CHARACTER')
-- comment: same widening as the block below in a single ALTER TABLE, so the history table is rebuilt once instead of 13 times (about 10 minutes on a 256 MB table). The block below then finds the columns widened and is marked as ran.
ALTER TABLE workflow_task_notify_gru_history
    MODIFY COLUMN status_text_guichet TEXT DEFAULT NULL,
    MODIFY COLUMN sender_name_guichet TEXT DEFAULT NULL,
    MODIFY COLUMN subject_guichet TEXT DEFAULT NULL,
    MODIFY COLUMN status_text_agent TEXT DEFAULT NULL,
    MODIFY COLUMN subject_email TEXT DEFAULT NULL,
    MODIFY COLUMN sender_name_email TEXT DEFAULT NULL,
    MODIFY COLUMN recipients_cc_email TEXT DEFAULT NULL,
    MODIFY COLUMN recipients_cci_email TEXT DEFAULT NULL,
    MODIFY COLUMN email_broadcast TEXT DEFAULT NULL,
    MODIFY COLUMN sender_name_broadcast TEXT DEFAULT NULL,
    MODIFY COLUMN subject_broadcast TEXT DEFAULT NULL,
    MODIFY COLUMN recipients_cc_broadcast TEXT DEFAULT NULL,
    MODIFY COLUMN recipients_cci_broadcast TEXT DEFAULT NULL;

-- changeset workflow-notifygru:upgrade_db_workflow_notifygru-3.0.1-3.1.0.sql dbms:mariadb,mysql
-- preconditions onFail:MARK_RAN onError:WARN
-- precondition-sql-check expectedResult:1 SELECT CASE WHEN COUNT(*) > 0 THEN 1 ELSE 0 END FROM information_schema.columns WHERE table_schema = database() AND table_name = 'workflow_task_notify_gru_history' AND column_name IN ('status_text_guichet', 'sender_name_guichet', 'subject_guichet', 'status_text_agent', 'subject_email', 'sender_name_email', 'recipients_cc_email', 'recipients_cci_email', 'email_broadcast', 'sender_name_broadcast', 'subject_broadcast', 'recipients_cc_broadcast', 'recipients_cci_broadcast') AND UPPER(data_type) IN ('VARCHAR', 'CHAR', 'CHARACTER VARYING', 'CHARACTER')
-- comment: the history keeps the rendered texts (markers replaced, mailing lists expanded): they can be longer than 255 characters
ALTER TABLE workflow_task_notify_gru_history MODIFY COLUMN status_text_guichet TEXT DEFAULT NULL;
ALTER TABLE workflow_task_notify_gru_history MODIFY COLUMN sender_name_guichet TEXT DEFAULT NULL;
ALTER TABLE workflow_task_notify_gru_history MODIFY COLUMN subject_guichet TEXT DEFAULT NULL;
ALTER TABLE workflow_task_notify_gru_history MODIFY COLUMN status_text_agent TEXT DEFAULT NULL;
ALTER TABLE workflow_task_notify_gru_history MODIFY COLUMN subject_email TEXT DEFAULT NULL;
ALTER TABLE workflow_task_notify_gru_history MODIFY COLUMN sender_name_email TEXT DEFAULT NULL;
ALTER TABLE workflow_task_notify_gru_history MODIFY COLUMN recipients_cc_email TEXT DEFAULT NULL;
ALTER TABLE workflow_task_notify_gru_history MODIFY COLUMN recipients_cci_email TEXT DEFAULT NULL;
ALTER TABLE workflow_task_notify_gru_history MODIFY COLUMN email_broadcast TEXT DEFAULT NULL;
ALTER TABLE workflow_task_notify_gru_history MODIFY COLUMN sender_name_broadcast TEXT DEFAULT NULL;
ALTER TABLE workflow_task_notify_gru_history MODIFY COLUMN subject_broadcast TEXT DEFAULT NULL;
ALTER TABLE workflow_task_notify_gru_history MODIFY COLUMN recipients_cc_broadcast TEXT DEFAULT NULL;
ALTER TABLE workflow_task_notify_gru_history MODIFY COLUMN recipients_cci_broadcast TEXT DEFAULT NULL;

-- changeset workflow-notifygru:upgrade_db_workflow_notifygru-3.0.1-3.1.0.sql-postgresql dbms:postgresql
-- preconditions onFail:MARK_RAN onError:WARN
-- PostgreSQL twin of the block above (ALTER TABLE ... MODIFY is MySQL / MariaDB only)
-- comment: the history keeps the rendered texts (markers replaced, mailing lists expanded): they can be longer than 255 characters
ALTER TABLE workflow_task_notify_gru_history
    ALTER COLUMN status_text_guichet TYPE TEXT, ALTER COLUMN status_text_guichet DROP DEFAULT, ALTER COLUMN status_text_guichet DROP NOT NULL,
    ALTER COLUMN sender_name_guichet TYPE TEXT, ALTER COLUMN sender_name_guichet DROP DEFAULT, ALTER COLUMN sender_name_guichet DROP NOT NULL,
    ALTER COLUMN subject_guichet TYPE TEXT, ALTER COLUMN subject_guichet DROP DEFAULT, ALTER COLUMN subject_guichet DROP NOT NULL,
    ALTER COLUMN status_text_agent TYPE TEXT, ALTER COLUMN status_text_agent DROP DEFAULT, ALTER COLUMN status_text_agent DROP NOT NULL,
    ALTER COLUMN subject_email TYPE TEXT, ALTER COLUMN subject_email DROP DEFAULT, ALTER COLUMN subject_email DROP NOT NULL,
    ALTER COLUMN sender_name_email TYPE TEXT, ALTER COLUMN sender_name_email DROP DEFAULT, ALTER COLUMN sender_name_email DROP NOT NULL,
    ALTER COLUMN recipients_cc_email TYPE TEXT, ALTER COLUMN recipients_cc_email DROP DEFAULT, ALTER COLUMN recipients_cc_email DROP NOT NULL,
    ALTER COLUMN recipients_cci_email TYPE TEXT, ALTER COLUMN recipients_cci_email DROP DEFAULT, ALTER COLUMN recipients_cci_email DROP NOT NULL,
    ALTER COLUMN email_broadcast TYPE TEXT, ALTER COLUMN email_broadcast DROP DEFAULT, ALTER COLUMN email_broadcast DROP NOT NULL,
    ALTER COLUMN sender_name_broadcast TYPE TEXT, ALTER COLUMN sender_name_broadcast DROP DEFAULT, ALTER COLUMN sender_name_broadcast DROP NOT NULL,
    ALTER COLUMN subject_broadcast TYPE TEXT, ALTER COLUMN subject_broadcast DROP DEFAULT, ALTER COLUMN subject_broadcast DROP NOT NULL,
    ALTER COLUMN recipients_cc_broadcast TYPE TEXT, ALTER COLUMN recipients_cc_broadcast DROP DEFAULT, ALTER COLUMN recipients_cc_broadcast DROP NOT NULL,
    ALTER COLUMN recipients_cci_broadcast TYPE TEXT, ALTER COLUMN recipients_cci_broadcast DROP DEFAULT, ALTER COLUMN recipients_cci_broadcast DROP NOT NULL;

-- changeset workflow-notifygru:upgrade_db_workflow_notifygru-3.0.1-3.1.0.sql-hsqldb dbms:hsqldb
-- preconditions onFail:MARK_RAN onError:WARN
-- HSQLDB twin of the MySQL / MariaDB block (ALTER TABLE ... MODIFY is MySQL / MariaDB only)
-- comment: the history keeps the rendered texts (markers replaced, mailing lists expanded): they can be longer than 255 characters. VARCHAR(32768) is the HSQLDB type the create script gives to TEXT (rule 12 of build-config).
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN status_text_guichet SET DATA TYPE VARCHAR(32768);
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN status_text_guichet DROP DEFAULT;
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN status_text_guichet SET NULL;
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN sender_name_guichet SET DATA TYPE VARCHAR(32768);
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN sender_name_guichet DROP DEFAULT;
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN sender_name_guichet SET NULL;
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN subject_guichet SET DATA TYPE VARCHAR(32768);
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN subject_guichet DROP DEFAULT;
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN subject_guichet SET NULL;
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN status_text_agent SET DATA TYPE VARCHAR(32768);
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN status_text_agent DROP DEFAULT;
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN status_text_agent SET NULL;
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN subject_email SET DATA TYPE VARCHAR(32768);
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN subject_email DROP DEFAULT;
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN subject_email SET NULL;
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN sender_name_email SET DATA TYPE VARCHAR(32768);
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN sender_name_email DROP DEFAULT;
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN sender_name_email SET NULL;
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN recipients_cc_email SET DATA TYPE VARCHAR(32768);
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN recipients_cc_email DROP DEFAULT;
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN recipients_cc_email SET NULL;
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN recipients_cci_email SET DATA TYPE VARCHAR(32768);
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN recipients_cci_email DROP DEFAULT;
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN recipients_cci_email SET NULL;
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN email_broadcast SET DATA TYPE VARCHAR(32768);
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN email_broadcast DROP DEFAULT;
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN email_broadcast SET NULL;
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN sender_name_broadcast SET DATA TYPE VARCHAR(32768);
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN sender_name_broadcast DROP DEFAULT;
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN sender_name_broadcast SET NULL;
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN subject_broadcast SET DATA TYPE VARCHAR(32768);
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN subject_broadcast DROP DEFAULT;
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN subject_broadcast SET NULL;
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN recipients_cc_broadcast SET DATA TYPE VARCHAR(32768);
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN recipients_cc_broadcast DROP DEFAULT;
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN recipients_cc_broadcast SET NULL;
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN recipients_cci_broadcast SET DATA TYPE VARCHAR(32768);
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN recipients_cci_broadcast DROP DEFAULT;
ALTER TABLE workflow_task_notify_gru_history ALTER COLUMN recipients_cci_broadcast SET NULL;

-- changeset workflow-notifygru:upgrade_db_workflow_notifygru-3.0.1-3.1.0-messages-cf.sql dbms:mariadb,mysql
-- preconditions onFail:MARK_RAN onError:WARN
-- precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns c JOIN information_schema.tables t ON t.table_schema = c.table_schema AND t.table_name = c.table_name WHERE c.table_schema = database() AND c.table_name = 'workflow_task_notify_gru_cf' AND c.column_name IN ('message_guichet', 'message_agent', 'message_email', 'message_sms', 'message_broadcast') AND c.collation_name <> t.table_collation
-- precondition-sql-check expectedResult:1 SELECT CASE WHEN COUNT(*) > 0 THEN 1 ELSE 0 END FROM information_schema.columns WHERE table_schema = database() AND table_name = 'workflow_task_notify_gru_cf' AND column_name IN ('message_guichet', 'message_agent', 'message_email', 'message_sms', 'message_broadcast') AND data_type = 'text'
-- comment: the v7 create scripts declared the messages TEXT (64 KB), the current create script declares them LONG VARCHAR (MEDIUMTEXT): no script widened them on the existing databases. One ALTER TABLE, one rebuild.
ALTER TABLE workflow_task_notify_gru_cf
    MODIFY COLUMN message_guichet MEDIUMTEXT DEFAULT NULL,
    MODIFY COLUMN message_agent MEDIUMTEXT DEFAULT NULL,
    MODIFY COLUMN message_email MEDIUMTEXT DEFAULT NULL,
    MODIFY COLUMN message_sms MEDIUMTEXT DEFAULT NULL,
    MODIFY COLUMN message_broadcast MEDIUMTEXT DEFAULT NULL;

-- changeset workflow-notifygru:upgrade_db_workflow_notifygru-3.0.1-3.1.0-messages-history.sql dbms:mariadb,mysql
-- preconditions onFail:MARK_RAN onError:WARN
-- precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns c JOIN information_schema.tables t ON t.table_schema = c.table_schema AND t.table_name = c.table_name WHERE c.table_schema = database() AND c.table_name = 'workflow_task_notify_gru_history' AND c.column_name IN ('message_guichet', 'message_agent', 'message_email', 'message_sms', 'message_broadcast') AND c.collation_name <> t.table_collation
-- precondition-sql-check expectedResult:1 SELECT CASE WHEN COUNT(*) > 0 THEN 1 ELSE 0 END FROM information_schema.columns WHERE table_schema = database() AND table_name = 'workflow_task_notify_gru_history' AND column_name IN ('message_guichet', 'message_agent', 'message_email', 'message_sms', 'message_broadcast') AND data_type = 'text'
-- comment: the v7 create scripts declared the messages TEXT (64 KB), the current create script declares them LONG VARCHAR (MEDIUMTEXT): no script widened them on the existing databases. One ALTER TABLE, one rebuild.
ALTER TABLE workflow_task_notify_gru_history
    MODIFY COLUMN message_guichet MEDIUMTEXT DEFAULT NULL,
    MODIFY COLUMN message_agent MEDIUMTEXT DEFAULT NULL,
    MODIFY COLUMN message_email MEDIUMTEXT DEFAULT NULL,
    MODIFY COLUMN message_sms MEDIUMTEXT DEFAULT NULL,
    MODIFY COLUMN message_broadcast MEDIUMTEXT DEFAULT NULL;

-- changeset workflow-notifygru:upgrade_db_workflow_notifygru-3.0.1-3.1.0-messages-cf-utf8mb4.sql dbms:mariadb,mysql
-- preconditions onFail:MARK_RAN onError:WARN
-- precondition-sql-check expectedResult:1 SELECT CASE WHEN COUNT(*) > 0 THEN 1 ELSE 0 END FROM information_schema.columns WHERE table_schema = database() AND table_name = 'workflow_task_notify_gru_cf' AND column_name IN ('message_guichet', 'message_agent', 'message_email', 'message_sms', 'message_broadcast') AND data_type = 'text'
-- comment: the block above is marked as ran when a message column has another character set than its table (a latin1 table holding utf8 messages): widened without a character set, the messages would be converted to the table one and the non latin1 characters refused. Widened here in utf8mb4, a lossless conversion from latin1 and utf8mb3.
ALTER TABLE workflow_task_notify_gru_cf
    MODIFY COLUMN message_guichet MEDIUMTEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    MODIFY COLUMN message_agent MEDIUMTEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    MODIFY COLUMN message_email MEDIUMTEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    MODIFY COLUMN message_sms MEDIUMTEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    MODIFY COLUMN message_broadcast MEDIUMTEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL;

-- changeset workflow-notifygru:upgrade_db_workflow_notifygru-3.0.1-3.1.0-messages-history-utf8mb4.sql dbms:mariadb,mysql
-- preconditions onFail:MARK_RAN onError:WARN
-- precondition-sql-check expectedResult:1 SELECT CASE WHEN COUNT(*) > 0 THEN 1 ELSE 0 END FROM information_schema.columns WHERE table_schema = database() AND table_name = 'workflow_task_notify_gru_history' AND column_name IN ('message_guichet', 'message_agent', 'message_email', 'message_sms', 'message_broadcast') AND data_type = 'text'
-- comment: the block above is marked as ran when a message column has another character set than its table (a latin1 table holding utf8 messages): widened without a character set, the messages would be converted to the table one and the non latin1 characters refused. Widened here in utf8mb4, a lossless conversion from latin1 and utf8mb3.
ALTER TABLE workflow_task_notify_gru_history
    MODIFY COLUMN message_guichet MEDIUMTEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    MODIFY COLUMN message_agent MEDIUMTEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    MODIFY COLUMN message_email MEDIUMTEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    MODIFY COLUMN message_sms MEDIUMTEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    MODIFY COLUMN message_broadcast MEDIUMTEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL;

-- changeset workflow-notifygru:upgrade_db_workflow_notifygru-3.0.1-3.1.0-generic-status
-- preconditions onFail:MARK_RAN onError:WARN
-- comment: demand_status now holds the generic status of the demand (EnumGenericStatus of library-grubusiness). The former "Closed demand" checkbox (1) becomes CLOSED (15)
UPDATE workflow_task_notify_gru_cf SET demand_status = 15 WHERE demand_status = 1;
