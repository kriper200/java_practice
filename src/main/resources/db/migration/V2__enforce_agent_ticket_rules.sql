ALTER TABLE ticket
    ADD CONSTRAINT fk_ticket_agent_category
    FOREIGN KEY (agent_id, category_id)
    REFERENCES support_agent_category (agent_id, category_id);

ALTER TABLE ticket
    ADD CONSTRAINT chk_queued_ticket_unassigned
    CHECK (status_code <> 'QUEUED' OR agent_id IS NULL);
