-- liquibase formatted sql
-- changeset workflow-notifygru:create_db_workflow_notifygru.sql
-- preconditions onFail:MARK_RAN onError:WARN
/*DROP TABLE IF EXISTS task_notify_gru_ef; */
DROP TABLE IF EXISTS workflow_task_notify_gru_cf;
DROP TABLE IF EXISTS workflow_task_notify_gru_history;

-- The messages (message_*) are declared LONG VARCHAR, without collation, to stay portable (MySQL/MariaDB, PostgreSQL, HSQLDB).
-- Adapt the character set and the collation of these columns to their content if needed:
-- notifications that hold emoticons, for example, need utf8mb4 on MySQL/MariaDB.


/*==============================================================*/
/* Table structure for table workflow_task_notify_gru_cf					*/
/*==============================================================*/


  
  
CREATE TABLE workflow_task_notify_gru_cf(
  id_task INT NOT NULL,
  id_spring_provider VARCHAR(255) DEFAULT NULL,
  marker_provider_ids VARCHAR(1000) NULL,
  demand_status INT DEFAULT  NULL, 
  crm_status_id INT DEFAULT  1, 
  set_onglet SMALLINT DEFAULT NULL,

  message_guichet LONG VARCHAR DEFAULT NULL,  
  status_text_guichet VARCHAR(255) DEFAULT  NULL,  
  sender_name_guichet VARCHAR(255) DEFAULT  NULL,  
  subject_guichet VARCHAR(255) DEFAULT  NULL,  
  demand_max_step_guichet SMALLINT DEFAULT 1 NULL,
  demand_user_current_step_guichet SMALLINT DEFAULT 1 NULL,
  is_active_onglet_guichet SMALLINT DEFAULT 0 NULL,

  status_text_agent  VARCHAR(255) DEFAULT  NULL,  
  message_agent LONG VARCHAR,  
  is_active_onglet_agent SMALLINT DEFAULT 0 NOT NULL,

  subject_email VARCHAR(255) DEFAULT   NULL,
  message_email LONG VARCHAR,  
  sender_name_email VARCHAR(255) DEFAULT   NULL,
  recipients_cc_email VARCHAR(255) DEFAULT   NULL,
  recipients_cci_email VARCHAR(255) DEFAULT   NULL,
  is_active_onglet_email SMALLINT  DEFAULT 0 NULL,

  message_sms LONG VARCHAR,
  billing_account_sms VARCHAR(255) DEFAULT   NULL,  
  billing_group_sms VARCHAR(255) DEFAULT   NULL,  
  is_active_onglet_sms SMALLINT DEFAULT 0 NOT NULL,

  id_mailing_list_broadcast INT DEFAULT NULL,
  email_broadcast VARCHAR(255) DEFAULT NULL,
  sender_name_broadcast VARCHAR(255) DEFAULT   NULL,
  subject_broadcast VARCHAR(255) DEFAULT   NULL,
  message_broadcast LONG VARCHAR,  
  recipients_cc_broadcast VARCHAR(255) DEFAULT   NULL,
  recipients_cci_broadcast VARCHAR(255) DEFAULT   NULL,
  is_active_onglet_broadcast SMALLINT  DEFAULT 0 NULL,

  PRIMARY KEY  (id_task)
  );


CREATE TABLE workflow_task_notify_gru_history(
  id_history INT NOT NULL,
  id_task INT NOT NULL,
  crm_status_id INT DEFAULT  1, 

  message_guichet LONG VARCHAR DEFAULT NULL,  
  status_text_guichet TEXT DEFAULT  NULL,  
  sender_name_guichet TEXT DEFAULT  NULL,  
  subject_guichet TEXT DEFAULT  NULL,  
  demand_max_step_guichet SMALLINT DEFAULT 1 NULL,
  demand_user_current_step_guichet SMALLINT DEFAULT 1 NULL,
  is_active_onglet_guichet SMALLINT DEFAULT 0 NULL,

  status_text_agent  TEXT DEFAULT  NULL,  
  message_agent LONG VARCHAR,  
  is_active_onglet_agent SMALLINT DEFAULT 0 NOT NULL,

  subject_email TEXT DEFAULT   NULL,
  message_email LONG VARCHAR,  
  sender_name_email TEXT DEFAULT   NULL,
  recipients_cc_email TEXT DEFAULT   NULL,
  recipients_cci_email TEXT DEFAULT   NULL,
  is_active_onglet_email SMALLINT  DEFAULT 0 NULL,

  message_sms LONG VARCHAR,
  billing_account_sms VARCHAR(255) DEFAULT   NULL, 
  billing_group_sms VARCHAR(255) DEFAULT   NULL,  
  is_active_onglet_sms SMALLINT DEFAULT 0 NOT NULL,

  id_mailing_list_broadcast INT DEFAULT NULL,
  email_broadcast TEXT DEFAULT NULL,
  sender_name_broadcast TEXT DEFAULT   NULL,
  subject_broadcast TEXT DEFAULT   NULL,
  message_broadcast LONG VARCHAR,  
  recipients_cc_broadcast TEXT DEFAULT   NULL,
  recipients_cci_broadcast TEXT DEFAULT   NULL,
  is_active_onglet_broadcast SMALLINT  DEFAULT 0 NULL,

  code_event VARCHAR(45) NULL ,
  type_event VARCHAR(45) NULL ,
  message_event TEXT NULL ,
  content_cleaned SMALLINT DEFAULT 0 NULL,

  PRIMARY KEY  (id_history, id_task)
  );


