-- liquibase formatted sql
--
-- Brings a database of the released 3.1.0 to 3.1.1. These changes were first written in upgrade_db_workflow_notifygru-3.0.1-3.1.0.sql,
-- after 3.1.0 was built: a database already at 3.1.0 never runs a script whose target is 3.1.0 or below. The guards mark a change that is
-- already there as ran. The decoding changesets rewrite the data once: they are guarded on the former changesets, whatever their result.
--

-- changeset workflow-notifygru:upgrade_db_workflow_notifygru-3.1.0-3.1.1.sql-postgresql dbms:postgresql
-- preconditions onFail:MARK_RAN onError:WARN
-- precondition-sql-check expectedResult:1 SELECT CASE WHEN COUNT(*) > 0 THEN 1 ELSE 0 END FROM information_schema.columns WHERE table_schema = current_schema() AND table_name = 'workflow_task_notify_gru_history' AND column_name IN ('status_text_guichet', 'sender_name_guichet', 'subject_guichet', 'status_text_agent', 'subject_email', 'sender_name_email', 'recipients_cc_email', 'recipients_cci_email', 'email_broadcast', 'sender_name_broadcast', 'subject_broadcast', 'recipients_cc_broadcast', 'recipients_cci_broadcast') AND data_type <> 'text'
-- comment guarded copy of upgrade_db_workflow_notifygru-3.0.1-3.1.0.sql-postgresql, which stays in its script and which the released 3.1.0 did not have: with liquibase.failOnError=false, a PostgreSQL database went through this version without this change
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

-- changeset workflow-notifygru:upgrade_db_workflow_notifygru-3.1.0-3.1.1-messages-cf.sql dbms:mariadb,mysql
-- preconditions onFail:MARK_RAN onError:WARN
-- precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns c JOIN information_schema.tables t ON t.table_schema = c.table_schema AND t.table_name = c.table_name WHERE c.table_schema = database() AND c.table_name = 'workflow_task_notify_gru_cf' AND c.column_name IN ('message_guichet', 'message_agent', 'message_email', 'message_sms', 'message_broadcast') AND c.collation_name <> t.table_collation
-- precondition-sql-check expectedResult:1 SELECT CASE WHEN COUNT(*) > 0 THEN 1 ELSE 0 END FROM information_schema.columns WHERE table_schema = database() AND table_name = 'workflow_task_notify_gru_cf' AND column_name IN ('message_guichet', 'message_agent', 'message_email', 'message_sms', 'message_broadcast') AND data_type = 'text'
-- comment formerly upgrade_db_workflow_notifygru-3.0.1-3.1.0-messages-cf.sql
-- comment: the v7 create scripts declared the messages TEXT (64 KB), the current create script declares them LONG VARCHAR (MEDIUMTEXT): no script widened them on the existing databases. One ALTER TABLE, one rebuild.
ALTER TABLE workflow_task_notify_gru_cf
    MODIFY COLUMN message_guichet MEDIUMTEXT DEFAULT NULL,
    MODIFY COLUMN message_agent MEDIUMTEXT DEFAULT NULL,
    MODIFY COLUMN message_email MEDIUMTEXT DEFAULT NULL,
    MODIFY COLUMN message_sms MEDIUMTEXT DEFAULT NULL,
    MODIFY COLUMN message_broadcast MEDIUMTEXT DEFAULT NULL;

-- changeset workflow-notifygru:upgrade_db_workflow_notifygru-3.1.0-3.1.1-messages-history.sql dbms:mariadb,mysql
-- preconditions onFail:MARK_RAN onError:WARN
-- precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns c JOIN information_schema.tables t ON t.table_schema = c.table_schema AND t.table_name = c.table_name WHERE c.table_schema = database() AND c.table_name = 'workflow_task_notify_gru_history' AND c.column_name IN ('message_guichet', 'message_agent', 'message_email', 'message_sms', 'message_broadcast') AND c.collation_name <> t.table_collation
-- precondition-sql-check expectedResult:1 SELECT CASE WHEN COUNT(*) > 0 THEN 1 ELSE 0 END FROM information_schema.columns WHERE table_schema = database() AND table_name = 'workflow_task_notify_gru_history' AND column_name IN ('message_guichet', 'message_agent', 'message_email', 'message_sms', 'message_broadcast') AND data_type = 'text'
-- comment formerly upgrade_db_workflow_notifygru-3.0.1-3.1.0-messages-history.sql
-- comment: the v7 create scripts declared the messages TEXT (64 KB), the current create script declares them LONG VARCHAR (MEDIUMTEXT): no script widened them on the existing databases. One ALTER TABLE, one rebuild.
ALTER TABLE workflow_task_notify_gru_history
    MODIFY COLUMN message_guichet MEDIUMTEXT DEFAULT NULL,
    MODIFY COLUMN message_agent MEDIUMTEXT DEFAULT NULL,
    MODIFY COLUMN message_email MEDIUMTEXT DEFAULT NULL,
    MODIFY COLUMN message_sms MEDIUMTEXT DEFAULT NULL,
    MODIFY COLUMN message_broadcast MEDIUMTEXT DEFAULT NULL;

-- changeset workflow-notifygru:upgrade_db_workflow_notifygru-3.1.0-3.1.1-messages-cf-utf8mb4.sql dbms:mariadb,mysql
-- preconditions onFail:MARK_RAN onError:WARN
-- precondition-sql-check expectedResult:1 SELECT CASE WHEN COUNT(*) > 0 THEN 1 ELSE 0 END FROM information_schema.columns WHERE table_schema = database() AND table_name = 'workflow_task_notify_gru_cf' AND column_name IN ('message_guichet', 'message_agent', 'message_email', 'message_sms', 'message_broadcast') AND data_type = 'text'
-- comment formerly upgrade_db_workflow_notifygru-3.0.1-3.1.0-messages-cf-utf8mb4.sql
-- comment: the block above is marked as ran when a message column has another character set than its table (a latin1 table holding utf8 messages): widened without a character set, the messages would be converted to the table one and the non latin1 characters refused. Widened here in utf8mb4, a lossless conversion from latin1 and utf8mb3.
ALTER TABLE workflow_task_notify_gru_cf
    MODIFY COLUMN message_guichet MEDIUMTEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    MODIFY COLUMN message_agent MEDIUMTEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    MODIFY COLUMN message_email MEDIUMTEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    MODIFY COLUMN message_sms MEDIUMTEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    MODIFY COLUMN message_broadcast MEDIUMTEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL;

-- changeset workflow-notifygru:upgrade_db_workflow_notifygru-3.1.0-3.1.1-messages-history-utf8mb4.sql dbms:mariadb,mysql
-- preconditions onFail:MARK_RAN onError:WARN
-- precondition-sql-check expectedResult:1 SELECT CASE WHEN COUNT(*) > 0 THEN 1 ELSE 0 END FROM information_schema.columns WHERE table_schema = database() AND table_name = 'workflow_task_notify_gru_history' AND column_name IN ('message_guichet', 'message_agent', 'message_email', 'message_sms', 'message_broadcast') AND data_type = 'text'
-- comment formerly upgrade_db_workflow_notifygru-3.0.1-3.1.0-messages-history-utf8mb4.sql
-- comment: the block above is marked as ran when a message column has another character set than its table (a latin1 table holding utf8 messages): widened without a character set, the messages would be converted to the table one and the non latin1 characters refused. Widened here in utf8mb4, a lossless conversion from latin1 and utf8mb3.
ALTER TABLE workflow_task_notify_gru_history
    MODIFY COLUMN message_guichet MEDIUMTEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    MODIFY COLUMN message_agent MEDIUMTEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    MODIFY COLUMN message_email MEDIUMTEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    MODIFY COLUMN message_sms MEDIUMTEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    MODIFY COLUMN message_broadcast MEDIUMTEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL;

-- changeset workflow-notifygru:upgrade_db_workflow_notifygru-3.1.0-3.1.1-generic-status
-- preconditions onFail:MARK_RAN onError:MARK_RAN
-- precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM DATABASECHANGELOG WHERE ID = 'upgrade_db_workflow_notifygru-3.0.1-3.1.0-generic-status' AND AUTHOR = 'workflow-notifygru'
-- comment formerly upgrade_db_workflow_notifygru-3.0.1-3.1.0-generic-status
-- comment: demand_status now holds the generic status of the demand (EnumGenericStatus of library-grubusiness). The former "Closed demand" checkbox (1) becomes CLOSED (15)
UPDATE workflow_task_notify_gru_cf SET demand_status = 15 WHERE demand_status = 1;

-- changeset workflow-notifygru:upgrade_db_workflow_notifygru-3.1.0-3.1.1-remove-hand-escaping.sql
-- comment formerly upgrade_db_workflow_notifygru-3.0.1-3.1.0-remove-hand-escaping.sql
-- LUT-36209: catch-up of workflow-notifygru:upgrade_db_workflow_notifygru-3.0.0-3.0.1.sql (LUT-33153). That block was added to
-- the develop branch after the 3.0.1 release was cut: the 3.0.1 war does not ship it and, its target version not being
-- above 3.0.1, a database installed or upgraded at 3.0.1 never runs it. Its body is copied as is below. It is
-- idempotent (a value without these built-ins is not updated): it runs again harmlessly on the databases that already
-- ran the original block, and the original block stays in place for the databases older than 3.0.1.
-- LUT-33153 (FreeMarker HTML auto-escaping): the notification texts of workflow_task_notify_gru_cf are FreeMarker
-- templates (with markers of the user data) rendered with HTML auto-escaping. Hand escaping (?html, ?xhtml, ?xml, ?rtf,
-- ?web_safe) no longer parses: the notification would fail at run time. It is removed; auto-escaping escapes the marker
-- values of the HTML messages, and the text fields (SMS, subjects, status texts, recipients) are written unescaped.
-- This script rewrites site data (table workflow_task_notify_gru_cf, the 12 columns below). Idempotent: a value without
-- these built-ins is not updated. workflow_task_notify_gru_history holds rendered texts, not templates: unchanged.
-- Not handled, to review by hand: <#escape>/<#noescape> directives, and a built-in inside a <script> of a message
-- (it needs ?js_string there). To list them before the upgrade:
--   SELECT id_task FROM workflow_task_notify_gru_cf WHERE CONCAT(COALESCE(message_guichet,''), COALESCE(message_agent,''),
--     COALESCE(message_email,''), COALESCE(message_broadcast,'')) LIKE '%<#escape%'
--     OR CONCAT(COALESCE(message_guichet,''), COALESCE(message_agent,''), COALESCE(message_email,''),
--     COALESCE(message_broadcast,'')) LIKE '%<script%';

UPDATE workflow_task_notify_gru_cf SET message_guichet = REPLACE( REPLACE( REPLACE( REPLACE( REPLACE( message_guichet, '?html', '' ), '?xhtml', '' ), '?xml', '' ), '?rtf', '' ), '?web_safe', '' )
  WHERE message_guichet LIKE '%?html%' OR message_guichet LIKE '%?xhtml%' OR message_guichet LIKE '%?xml%' OR message_guichet LIKE '%?rtf%' OR message_guichet LIKE '%?web_safe%';
UPDATE workflow_task_notify_gru_cf SET status_text_guichet = REPLACE( REPLACE( REPLACE( REPLACE( REPLACE( status_text_guichet, '?html', '' ), '?xhtml', '' ), '?xml', '' ), '?rtf', '' ), '?web_safe', '' )
  WHERE status_text_guichet LIKE '%?html%' OR status_text_guichet LIKE '%?xhtml%' OR status_text_guichet LIKE '%?xml%' OR status_text_guichet LIKE '%?rtf%' OR status_text_guichet LIKE '%?web_safe%';
UPDATE workflow_task_notify_gru_cf SET subject_guichet = REPLACE( REPLACE( REPLACE( REPLACE( REPLACE( subject_guichet, '?html', '' ), '?xhtml', '' ), '?xml', '' ), '?rtf', '' ), '?web_safe', '' )
  WHERE subject_guichet LIKE '%?html%' OR subject_guichet LIKE '%?xhtml%' OR subject_guichet LIKE '%?xml%' OR subject_guichet LIKE '%?rtf%' OR subject_guichet LIKE '%?web_safe%';
UPDATE workflow_task_notify_gru_cf SET status_text_agent = REPLACE( REPLACE( REPLACE( REPLACE( REPLACE( status_text_agent, '?html', '' ), '?xhtml', '' ), '?xml', '' ), '?rtf', '' ), '?web_safe', '' )
  WHERE status_text_agent LIKE '%?html%' OR status_text_agent LIKE '%?xhtml%' OR status_text_agent LIKE '%?xml%' OR status_text_agent LIKE '%?rtf%' OR status_text_agent LIKE '%?web_safe%';
UPDATE workflow_task_notify_gru_cf SET message_agent = REPLACE( REPLACE( REPLACE( REPLACE( REPLACE( message_agent, '?html', '' ), '?xhtml', '' ), '?xml', '' ), '?rtf', '' ), '?web_safe', '' )
  WHERE message_agent LIKE '%?html%' OR message_agent LIKE '%?xhtml%' OR message_agent LIKE '%?xml%' OR message_agent LIKE '%?rtf%' OR message_agent LIKE '%?web_safe%';
UPDATE workflow_task_notify_gru_cf SET subject_email = REPLACE( REPLACE( REPLACE( REPLACE( REPLACE( subject_email, '?html', '' ), '?xhtml', '' ), '?xml', '' ), '?rtf', '' ), '?web_safe', '' )
  WHERE subject_email LIKE '%?html%' OR subject_email LIKE '%?xhtml%' OR subject_email LIKE '%?xml%' OR subject_email LIKE '%?rtf%' OR subject_email LIKE '%?web_safe%';
UPDATE workflow_task_notify_gru_cf SET message_email = REPLACE( REPLACE( REPLACE( REPLACE( REPLACE( message_email, '?html', '' ), '?xhtml', '' ), '?xml', '' ), '?rtf', '' ), '?web_safe', '' )
  WHERE message_email LIKE '%?html%' OR message_email LIKE '%?xhtml%' OR message_email LIKE '%?xml%' OR message_email LIKE '%?rtf%' OR message_email LIKE '%?web_safe%';
UPDATE workflow_task_notify_gru_cf SET message_sms = REPLACE( REPLACE( REPLACE( REPLACE( REPLACE( message_sms, '?html', '' ), '?xhtml', '' ), '?xml', '' ), '?rtf', '' ), '?web_safe', '' )
  WHERE message_sms LIKE '%?html%' OR message_sms LIKE '%?xhtml%' OR message_sms LIKE '%?xml%' OR message_sms LIKE '%?rtf%' OR message_sms LIKE '%?web_safe%';
UPDATE workflow_task_notify_gru_cf SET email_broadcast = REPLACE( REPLACE( REPLACE( REPLACE( REPLACE( email_broadcast, '?html', '' ), '?xhtml', '' ), '?xml', '' ), '?rtf', '' ), '?web_safe', '' )
  WHERE email_broadcast LIKE '%?html%' OR email_broadcast LIKE '%?xhtml%' OR email_broadcast LIKE '%?xml%' OR email_broadcast LIKE '%?rtf%' OR email_broadcast LIKE '%?web_safe%';
UPDATE workflow_task_notify_gru_cf SET recipients_cc_broadcast = REPLACE( REPLACE( REPLACE( REPLACE( REPLACE( recipients_cc_broadcast, '?html', '' ), '?xhtml', '' ), '?xml', '' ), '?rtf', '' ), '?web_safe', '' )
  WHERE recipients_cc_broadcast LIKE '%?html%' OR recipients_cc_broadcast LIKE '%?xhtml%' OR recipients_cc_broadcast LIKE '%?xml%' OR recipients_cc_broadcast LIKE '%?rtf%' OR recipients_cc_broadcast LIKE '%?web_safe%';
UPDATE workflow_task_notify_gru_cf SET subject_broadcast = REPLACE( REPLACE( REPLACE( REPLACE( REPLACE( subject_broadcast, '?html', '' ), '?xhtml', '' ), '?xml', '' ), '?rtf', '' ), '?web_safe', '' )
  WHERE subject_broadcast LIKE '%?html%' OR subject_broadcast LIKE '%?xhtml%' OR subject_broadcast LIKE '%?xml%' OR subject_broadcast LIKE '%?rtf%' OR subject_broadcast LIKE '%?web_safe%';
UPDATE workflow_task_notify_gru_cf SET message_broadcast = REPLACE( REPLACE( REPLACE( REPLACE( REPLACE( message_broadcast, '?html', '' ), '?xhtml', '' ), '?xml', '' ), '?rtf', '' ), '?web_safe', '' )
  WHERE message_broadcast LIKE '%?html%' OR message_broadcast LIKE '%?xhtml%' OR message_broadcast LIKE '%?xml%' OR message_broadcast LIKE '%?rtf%' OR message_broadcast LIKE '%?web_safe%';

-- changeset workflow-notifygru:upgrade_db_workflow_notifygru-3.1.0-3.1.1-decode-entities.sql
-- preconditions onFail:MARK_RAN onError:MARK_RAN
-- precondition-sql-check expectedResult:0 SELECT COUNT(1) FROM DATABASECHANGELOG WHERE ID='upgrade_db_workflow_notifygru-3.0.0-3.0.1.sql-decode-entities' AND AUTHOR='workflow-notifygru'
-- precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM DATABASECHANGELOG WHERE ID = 'upgrade_db_workflow_notifygru-3.0.1-3.1.0-decode-entities.sql' AND AUTHOR = 'workflow-notifygru'
-- comment formerly upgrade_db_workflow_notifygru-3.0.1-3.1.0-decode-entities.sql
-- LUT-36209: catch-up of workflow-notifygru:upgrade_db_workflow_notifygru-3.0.0-3.0.1.sql-decode-entities (LUT-34109), added to the
-- develop branch after the 3.0.1 release was cut: a database installed or upgraded at 3.0.1 never runs it. Its body is
-- copied as is below. Guarded by the original id: a database that already ran it (installed before 3.0.1 and upgraded
-- with a 3.1.0 snapshot or beta), or that recorded it at install (fresh install of a 3.1.0 version, data never filtered),
-- marks this block as ran without decoding a second time. The decoding assumes that the data was typed under the
-- input filter of lutece-core 8.0.x; back up the database before the upgrade.
-- comment decodes, once, the HTML entities the removed input filter of lutece-core 8 (sanitizeFilterMode, LUT-34109) wrote into the plain text values: the text fields of workflow_task_notify_gru_cf: status texts, subjects, sender names, recipients, broadcast e-mail and SMS message. The four messages typed with the rich text editor (guichet, agent, e-mail, broadcast) are left as they are, as are the billing account and group (identifiers) and workflow_task_notify_gru_history (texts rendered and sent at the time).
-- This block rewrites the data of the site. Back up the database before the upgrade. It must run ONCE only: run
-- again, it would decode a second time a text that really holds an entity (a typed &lt; stored as &amp;lt; becomes &lt;
-- once, then < the second time). Only the values matching LIKE '%&%;%' are concerned; to list them before the upgrade,
-- run the WHERE clauses below in a SELECT.
UPDATE workflow_task_notify_gru_cf SET status_text_guichet = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(status_text_guichet, '&#39;', ''''), '&#x27;', ''''), '&#34;', '"'), '&quot;', '"'), '&#96;', '`'), '&#61;', '='), '&#64;', '@'), '&#43;', '+'), '&lt;', '<'), '&gt;', '>'), '&amp;', '&') WHERE status_text_guichet LIKE '%&%;%';
UPDATE workflow_task_notify_gru_cf SET sender_name_guichet = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(sender_name_guichet, '&#39;', ''''), '&#x27;', ''''), '&#34;', '"'), '&quot;', '"'), '&#96;', '`'), '&#61;', '='), '&#64;', '@'), '&#43;', '+'), '&lt;', '<'), '&gt;', '>'), '&amp;', '&') WHERE sender_name_guichet LIKE '%&%;%';
UPDATE workflow_task_notify_gru_cf SET subject_guichet = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(subject_guichet, '&#39;', ''''), '&#x27;', ''''), '&#34;', '"'), '&quot;', '"'), '&#96;', '`'), '&#61;', '='), '&#64;', '@'), '&#43;', '+'), '&lt;', '<'), '&gt;', '>'), '&amp;', '&') WHERE subject_guichet LIKE '%&%;%';
UPDATE workflow_task_notify_gru_cf SET status_text_agent = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(status_text_agent, '&#39;', ''''), '&#x27;', ''''), '&#34;', '"'), '&quot;', '"'), '&#96;', '`'), '&#61;', '='), '&#64;', '@'), '&#43;', '+'), '&lt;', '<'), '&gt;', '>'), '&amp;', '&') WHERE status_text_agent LIKE '%&%;%';
UPDATE workflow_task_notify_gru_cf SET subject_email = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(subject_email, '&#39;', ''''), '&#x27;', ''''), '&#34;', '"'), '&quot;', '"'), '&#96;', '`'), '&#61;', '='), '&#64;', '@'), '&#43;', '+'), '&lt;', '<'), '&gt;', '>'), '&amp;', '&') WHERE subject_email LIKE '%&%;%';
UPDATE workflow_task_notify_gru_cf SET sender_name_email = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(sender_name_email, '&#39;', ''''), '&#x27;', ''''), '&#34;', '"'), '&quot;', '"'), '&#96;', '`'), '&#61;', '='), '&#64;', '@'), '&#43;', '+'), '&lt;', '<'), '&gt;', '>'), '&amp;', '&') WHERE sender_name_email LIKE '%&%;%';
UPDATE workflow_task_notify_gru_cf SET recipients_cc_email = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(recipients_cc_email, '&#39;', ''''), '&#x27;', ''''), '&#34;', '"'), '&quot;', '"'), '&#96;', '`'), '&#61;', '='), '&#64;', '@'), '&#43;', '+'), '&lt;', '<'), '&gt;', '>'), '&amp;', '&') WHERE recipients_cc_email LIKE '%&%;%';
UPDATE workflow_task_notify_gru_cf SET recipients_cci_email = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(recipients_cci_email, '&#39;', ''''), '&#x27;', ''''), '&#34;', '"'), '&quot;', '"'), '&#96;', '`'), '&#61;', '='), '&#64;', '@'), '&#43;', '+'), '&lt;', '<'), '&gt;', '>'), '&amp;', '&') WHERE recipients_cci_email LIKE '%&%;%';
UPDATE workflow_task_notify_gru_cf SET message_sms = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(message_sms, '&#39;', ''''), '&#x27;', ''''), '&#34;', '"'), '&quot;', '"'), '&#96;', '`'), '&#61;', '='), '&#64;', '@'), '&#43;', '+'), '&lt;', '<'), '&gt;', '>'), '&amp;', '&') WHERE message_sms LIKE '%&%;%';
UPDATE workflow_task_notify_gru_cf SET email_broadcast = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(email_broadcast, '&#39;', ''''), '&#x27;', ''''), '&#34;', '"'), '&quot;', '"'), '&#96;', '`'), '&#61;', '='), '&#64;', '@'), '&#43;', '+'), '&lt;', '<'), '&gt;', '>'), '&amp;', '&') WHERE email_broadcast LIKE '%&%;%';
UPDATE workflow_task_notify_gru_cf SET sender_name_broadcast = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(sender_name_broadcast, '&#39;', ''''), '&#x27;', ''''), '&#34;', '"'), '&quot;', '"'), '&#96;', '`'), '&#61;', '='), '&#64;', '@'), '&#43;', '+'), '&lt;', '<'), '&gt;', '>'), '&amp;', '&') WHERE sender_name_broadcast LIKE '%&%;%';
UPDATE workflow_task_notify_gru_cf SET subject_broadcast = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(subject_broadcast, '&#39;', ''''), '&#x27;', ''''), '&#34;', '"'), '&quot;', '"'), '&#96;', '`'), '&#61;', '='), '&#64;', '@'), '&#43;', '+'), '&lt;', '<'), '&gt;', '>'), '&amp;', '&') WHERE subject_broadcast LIKE '%&%;%';
UPDATE workflow_task_notify_gru_cf SET recipients_cc_broadcast = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(recipients_cc_broadcast, '&#39;', ''''), '&#x27;', ''''), '&#34;', '"'), '&quot;', '"'), '&#96;', '`'), '&#61;', '='), '&#64;', '@'), '&#43;', '+'), '&lt;', '<'), '&gt;', '>'), '&amp;', '&') WHERE recipients_cc_broadcast LIKE '%&%;%';
UPDATE workflow_task_notify_gru_cf SET recipients_cci_broadcast = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(recipients_cci_broadcast, '&#39;', ''''), '&#x27;', ''''), '&#34;', '"'), '&quot;', '"'), '&#96;', '`'), '&#61;', '='), '&#64;', '@'), '&#43;', '+'), '&lt;', '<'), '&gt;', '>'), '&amp;', '&') WHERE recipients_cci_broadcast LIKE '%&%;%';

-- changeset workflow-notifygru:upgrade_db_workflow_notifygru-3.1.0-3.1.1-decode-entities-history.sql
-- preconditions onFail:MARK_RAN onError:MARK_RAN
-- precondition-sql-check expectedResult:0 SELECT COUNT(1) FROM DATABASECHANGELOG WHERE ID='upgrade_db_workflow_notifygru-3.0.0-3.0.1.sql-decode-entities-history' AND AUTHOR='workflow-notifygru'
-- precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM DATABASECHANGELOG WHERE ID = 'upgrade_db_workflow_notifygru-3.0.1-3.1.0-decode-entities-history.sql' AND AUTHOR = 'workflow-notifygru'
-- comment formerly upgrade_db_workflow_notifygru-3.0.1-3.1.0-decode-entities-history.sql
-- LUT-36209: catch-up of workflow-notifygru:upgrade_db_workflow_notifygru-3.0.0-3.0.1.sql-decode-entities-history (LUT-34109), added
-- to the develop branch after the 3.0.1 release was cut: a database installed or upgraded at 3.0.1 never runs it. Its
-- body is copied as is below. Guarded by the original id, as the block above: never decoded twice.
-- comment decodes, once, the HTML entities the removed input filter of lutece-core 8 (sanitizeFilterMode, LUT-34109) wrote into workflow_task_notify_gru_history, in the columns that hold a copy of a plain text field of the task configuration (NotificationToHistory): the status texts, the sender names, the e-mail recipients (cc, cci) and the broadcast cci. The subjects, the SMS message, the broadcast recipients and cc and the four messages are rendered from the configuration with the markers of the resource when the notification is sent: rendered values, which the rendering may have escaped, left as they are, as are the billing account and group (identifiers) and the event code, type and message (returned by the notification service).
-- This block rewrites the data of the site. Back up the database before the upgrade. It must run ONCE only: run
-- again, it would decode a second time a text that really holds an entity (a typed &lt; stored as &amp;lt; becomes &lt;
-- once, then < the second time). Only the values matching LIKE '%&%;%' are concerned; to list them before the upgrade,
-- run the WHERE clauses below in a SELECT.
UPDATE workflow_task_notify_gru_history SET status_text_guichet = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(status_text_guichet, '&#39;', ''''), '&#x27;', ''''), '&#34;', '"'), '&quot;', '"'), '&#96;', '`'), '&#61;', '='), '&#64;', '@'), '&#43;', '+'), '&lt;', '<'), '&gt;', '>'), '&amp;', '&') WHERE status_text_guichet LIKE '%&%;%';
UPDATE workflow_task_notify_gru_history SET sender_name_guichet = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(sender_name_guichet, '&#39;', ''''), '&#x27;', ''''), '&#34;', '"'), '&quot;', '"'), '&#96;', '`'), '&#61;', '='), '&#64;', '@'), '&#43;', '+'), '&lt;', '<'), '&gt;', '>'), '&amp;', '&') WHERE sender_name_guichet LIKE '%&%;%';
UPDATE workflow_task_notify_gru_history SET status_text_agent = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(status_text_agent, '&#39;', ''''), '&#x27;', ''''), '&#34;', '"'), '&quot;', '"'), '&#96;', '`'), '&#61;', '='), '&#64;', '@'), '&#43;', '+'), '&lt;', '<'), '&gt;', '>'), '&amp;', '&') WHERE status_text_agent LIKE '%&%;%';
UPDATE workflow_task_notify_gru_history SET sender_name_email = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(sender_name_email, '&#39;', ''''), '&#x27;', ''''), '&#34;', '"'), '&quot;', '"'), '&#96;', '`'), '&#61;', '='), '&#64;', '@'), '&#43;', '+'), '&lt;', '<'), '&gt;', '>'), '&amp;', '&') WHERE sender_name_email LIKE '%&%;%';
UPDATE workflow_task_notify_gru_history SET recipients_cc_email = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(recipients_cc_email, '&#39;', ''''), '&#x27;', ''''), '&#34;', '"'), '&quot;', '"'), '&#96;', '`'), '&#61;', '='), '&#64;', '@'), '&#43;', '+'), '&lt;', '<'), '&gt;', '>'), '&amp;', '&') WHERE recipients_cc_email LIKE '%&%;%';
UPDATE workflow_task_notify_gru_history SET recipients_cci_email = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(recipients_cci_email, '&#39;', ''''), '&#x27;', ''''), '&#34;', '"'), '&quot;', '"'), '&#96;', '`'), '&#61;', '='), '&#64;', '@'), '&#43;', '+'), '&lt;', '<'), '&gt;', '>'), '&amp;', '&') WHERE recipients_cci_email LIKE '%&%;%';
UPDATE workflow_task_notify_gru_history SET sender_name_broadcast = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(sender_name_broadcast, '&#39;', ''''), '&#x27;', ''''), '&#34;', '"'), '&quot;', '"'), '&#96;', '`'), '&#61;', '='), '&#64;', '@'), '&#43;', '+'), '&lt;', '<'), '&gt;', '>'), '&amp;', '&') WHERE sender_name_broadcast LIKE '%&%;%';
UPDATE workflow_task_notify_gru_history SET recipients_cci_broadcast = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(recipients_cci_broadcast, '&#39;', ''''), '&#x27;', ''''), '&#34;', '"'), '&quot;', '"'), '&#96;', '`'), '&#61;', '='), '&#64;', '@'), '&#43;', '+'), '&lt;', '<'), '&gt;', '>'), '&amp;', '&') WHERE recipients_cci_broadcast LIKE '%&%;%';
