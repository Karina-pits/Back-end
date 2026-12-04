package com.clinic.integration.port;

/**
 * Усе, що вміє адаптер (HTTP або gRPC): обидва порти разом.
 * У застосунку існує рівно один бін цього типу, його вибирає властивість
 * integration.notification.client.
 */
public interface NotificationGateway extends NotificationLookup, NotificationStatsLookup {
}
