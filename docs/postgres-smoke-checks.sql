\set ON_ERROR_STOP on

BEGIN;

INSERT INTO player (nickname, email, account_status)
VALUES ('stage5_smoke_owner', 'stage5-owner@example.test', 'ACTIVE');
INSERT INTO player (nickname, email, account_status)
VALUES ('stage5_smoke_other', 'stage5-other@example.test', 'ACTIVE');
INSERT INTO category (category_name, priority_weight)
VALUES ('stage5_smoke_category', 2.0);
INSERT INTO category (category_name, priority_weight)
VALUES ('stage5_smoke_other_category', 1.0);
INSERT INTO support_agent (full_name, max_tickets, is_online)
VALUES ('Stage 5 Smoke Agent', 3, TRUE);

INSERT INTO support_agent_category (agent_id, category_id)
SELECT agent.id, category.id
FROM support_agent AS agent, category
WHERE agent.full_name = 'Stage 5 Smoke Agent'
  AND category.category_name = 'stage5_smoke_category';

INSERT INTO ticket (player_id, agent_id, category_id, status_code, description)
SELECT player.id, agent.id, category.id, 'IN_PROGRESS', 'stage5 smoke ticket'
FROM player, support_agent AS agent, category
WHERE player.nickname = 'stage5_smoke_owner'
  AND agent.full_name = 'Stage 5 Smoke Agent'
  AND category.category_name = 'stage5_smoke_category';

INSERT INTO ticket_message (ticket_id, sender_type, sender_player_id, message_text)
SELECT ticket.id, 'PLAYER', player.id, 'Initial player message'
FROM ticket, player
WHERE ticket.description = 'stage5 smoke ticket'
  AND player.nickname = 'stage5_smoke_owner';

DO $$
DECLARE
    v_owner_id BIGINT;
    v_other_player_id BIGINT;
    v_category_id BIGINT;
    v_other_category_id BIGINT;
    v_agent_id BIGINT;
    v_ticket_id BIGINT;
    v_active_count INTEGER;
    error_message TEXT;
BEGIN
    SELECT id INTO v_owner_id FROM player WHERE nickname = 'stage5_smoke_owner';
    SELECT id INTO v_other_player_id FROM player WHERE nickname = 'stage5_smoke_other';
    SELECT id INTO v_category_id FROM category WHERE category_name = 'stage5_smoke_category';
    SELECT id INTO v_other_category_id FROM category
    WHERE category_name = 'stage5_smoke_other_category';
    SELECT id INTO v_agent_id FROM support_agent WHERE full_name = 'Stage 5 Smoke Agent';
    SELECT id INTO v_ticket_id FROM ticket WHERE description = 'stage5 smoke ticket';

    SELECT active_tickets INTO v_active_count
    FROM support_agent_load WHERE support_agent_load.agent_id = v_agent_id;
    IF v_active_count <> 1 THEN
        RAISE EXCEPTION 'Expected one active ticket, got %', v_active_count;
    END IF;

    BEGIN
        INSERT INTO ticket (player_id, agent_id, category_id, status_code, description)
        VALUES (v_owner_id, v_agent_id, v_other_category_id, 'IN_PROGRESS',
                'ticket with unsupported category');
        RAISE EXCEPTION 'Ticket accepted an agent without this category'
            USING ERRCODE = 'P0002';
    EXCEPTION
        WHEN foreign_key_violation THEN
            RAISE NOTICE 'PASS: an assigned agent must support the ticket category';
    END;

    BEGIN
        INSERT INTO ticket (player_id, agent_id, category_id, status_code, description)
        VALUES (v_owner_id, v_agent_id, v_category_id, 'QUEUED',
                'queued ticket with assigned agent');
        RAISE EXCEPTION 'Queued ticket accepted an assigned agent'
            USING ERRCODE = 'P0002';
    EXCEPTION
        WHEN check_violation THEN
            RAISE NOTICE 'PASS: a queued ticket cannot have an assigned agent';
    END;

    BEGIN
        INSERT INTO ticket_message (ticket_id, sender_type, sender_player_id, message_text)
        VALUES (v_ticket_id, 'PLAYER', v_other_player_id, 'Message from wrong player');
        RAISE EXCEPTION 'Ticket accepted a message from another player'
            USING ERRCODE = 'P0002';
    EXCEPTION
        WHEN foreign_key_violation THEN
            RAISE NOTICE 'PASS: a player can only write to their own ticket';
    END;

    BEGIN
        INSERT INTO ticket_message (
            ticket_id, sender_type, sender_player_id, sender_agent_id, message_text
        ) VALUES (v_ticket_id, 'PLAYER', v_owner_id, v_agent_id, 'Invalid sender combination');
        RAISE EXCEPTION 'Ticket accepted two sender identities'
            USING ERRCODE = 'P0002';
    EXCEPTION
        WHEN check_violation THEN
            RAISE NOTICE 'PASS: a message has exactly one sender';
    END;

    BEGIN
        INSERT INTO ticket (player_id, category_id, status_code, description)
        VALUES (v_owner_id, v_category_id, 'NEW', 'ticket without first message');
        SET CONSTRAINTS ticket_requires_player_message IMMEDIATE;
        RAISE EXCEPTION 'Ticket was committed without a player message'
            USING ERRCODE = 'P0002';
    EXCEPTION
        WHEN raise_exception THEN
            GET STACKED DIAGNOSTICS error_message = MESSAGE_TEXT;
            IF error_message NOT LIKE 'Ticket % must have an initial player message' THEN
                RAISE;
            END IF;
            RAISE NOTICE 'PASS: a ticket cannot be committed without its first player message';
    END;

    UPDATE ticket SET status_code = 'CLOSED' WHERE id = v_ticket_id;
    SELECT active_tickets INTO v_active_count
    FROM support_agent_load WHERE support_agent_load.agent_id = v_agent_id;
    IF v_active_count <> 0 THEN
        RAISE EXCEPTION 'Expected no active tickets after closure, got %', v_active_count;
    END IF;
    RAISE NOTICE 'PASS: support_agent_load updates when a ticket is closed';
END;
$$;

ROLLBACK;
