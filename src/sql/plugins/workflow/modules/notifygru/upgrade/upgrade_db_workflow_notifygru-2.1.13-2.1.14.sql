-- liquibase formatted sql
-- changeset workflow-notifygru:upgrade_db_workflow_notifygru-2.1.13-2.1.14.sql
-- preconditions onFail:MARK_RAN onError:WARN
-- comment: demand_status now holds the generic status of the demand (EnumGenericStatus of library-grubusiness). The former "Closed demand" checkbox (1) becomes CLOSED (15)
UPDATE workflow_task_notify_gru_cf SET demand_status = 15 WHERE demand_status = 1;
