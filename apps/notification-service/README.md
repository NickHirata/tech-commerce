# Notification service

The service consumes `CONFIRMED` and `CANCELLED` order events from RabbitMQ. It sends email, WhatsApp, or both, depending on the enabled channels.

## Email

Set `NOTIFICATIONS_EMAIL_ENABLED=true`, `NOTIFICATIONS_EMAIL_FROM`, `SMTP_HOST`, `SMTP_PORT`, `SMTP_USERNAME`, and `SMTP_PASSWORD`.

## WhatsApp

Set `NOTIFICATIONS_WHATSAPP_ENABLED=true`, `WHATSAPP_PHONE_NUMBER_ID`, `WHATSAPP_ACCESS_TOKEN`, and `WHATSAPP_GRAPH_API_VERSION`. Configure `WHATSAPP_CONFIRMED_TEMPLATE` and `WHATSAPP_CANCELLED_TEMPLATE` to approved WhatsApp Business templates in `pt_BR` (or set `WHATSAPP_TEMPLATE_LANGUAGE`). Each template must accept the order ID as its first body parameter.

Customers need a phone number and explicit WhatsApp opt-in. Store the phone in international format (E.164); the order service strips punctuation when sending.

The sender uses Meta's WhatsApp Cloud API `POST /{phone-number-id}/messages` endpoint with a bearer token. See [Meta's WhatsApp Cloud API collection](https://www.postman.com/meta/whatsapp-business-platform/documentation/wlk6lh4/whatsapp-cloud-api).

## Delivery guarantees

Order status changes are written to the order service's PostgreSQL `outbox_events` table in the same transaction as the order update. The outbox publisher retries failed RabbitMQ sends and sets `published_at` only after a positive broker publisher confirmation and successful routing. This timestamp is stored in the order service database; the event payload is cleared after confirmation to avoid retaining customer contact data there.

After enabled channel sends succeed, the notification consumer writes an `eventId` receipt and submitted channel names to `notification_receipts` in PostgreSQL. RabbitMQ acknowledges the delivery after the consumer transaction commits. This makes completed redeliveries idempotent and records which service and channels processed the event.

The outbox is at-least-once: a process can stop after RabbitMQ confirms a message but before `published_at` is saved, causing a retry. The notification receipt prevents repeats after a completed delivery; a crash between an external provider accepting a message and the receipt commit can still cause a duplicate.
