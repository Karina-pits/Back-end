package com.clinic.contracts.notification;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 * <pre>
 * Дані, якими володіє notification-service. Сервіс clinic-service лише запитує їх.
 * </pre>
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.66.0)",
    comments = "Source: notification.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class NotificationQueryGrpc {

  private NotificationQueryGrpc() {}

  public static final java.lang.String SERVICE_NAME = "clinic.notification.v1.NotificationQuery";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<com.clinic.contracts.notification.AppointmentRequest,
      com.clinic.contracts.notification.NotificationReply> getGetLatestNotificationMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetLatestNotification",
      requestType = com.clinic.contracts.notification.AppointmentRequest.class,
      responseType = com.clinic.contracts.notification.NotificationReply.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.clinic.contracts.notification.AppointmentRequest,
      com.clinic.contracts.notification.NotificationReply> getGetLatestNotificationMethod() {
    io.grpc.MethodDescriptor<com.clinic.contracts.notification.AppointmentRequest, com.clinic.contracts.notification.NotificationReply> getGetLatestNotificationMethod;
    if ((getGetLatestNotificationMethod = NotificationQueryGrpc.getGetLatestNotificationMethod) == null) {
      synchronized (NotificationQueryGrpc.class) {
        if ((getGetLatestNotificationMethod = NotificationQueryGrpc.getGetLatestNotificationMethod) == null) {
          NotificationQueryGrpc.getGetLatestNotificationMethod = getGetLatestNotificationMethod =
              io.grpc.MethodDescriptor.<com.clinic.contracts.notification.AppointmentRequest, com.clinic.contracts.notification.NotificationReply>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetLatestNotification"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.clinic.contracts.notification.AppointmentRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.clinic.contracts.notification.NotificationReply.getDefaultInstance()))
              .setSchemaDescriptor(new NotificationQueryMethodDescriptorSupplier("GetLatestNotification"))
              .build();
        }
      }
    }
    return getGetLatestNotificationMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.clinic.contracts.notification.AppointmentRequest,
      com.clinic.contracts.notification.NotificationListReply> getListNotificationsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ListNotifications",
      requestType = com.clinic.contracts.notification.AppointmentRequest.class,
      responseType = com.clinic.contracts.notification.NotificationListReply.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.clinic.contracts.notification.AppointmentRequest,
      com.clinic.contracts.notification.NotificationListReply> getListNotificationsMethod() {
    io.grpc.MethodDescriptor<com.clinic.contracts.notification.AppointmentRequest, com.clinic.contracts.notification.NotificationListReply> getListNotificationsMethod;
    if ((getListNotificationsMethod = NotificationQueryGrpc.getListNotificationsMethod) == null) {
      synchronized (NotificationQueryGrpc.class) {
        if ((getListNotificationsMethod = NotificationQueryGrpc.getListNotificationsMethod) == null) {
          NotificationQueryGrpc.getListNotificationsMethod = getListNotificationsMethod =
              io.grpc.MethodDescriptor.<com.clinic.contracts.notification.AppointmentRequest, com.clinic.contracts.notification.NotificationListReply>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ListNotifications"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.clinic.contracts.notification.AppointmentRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.clinic.contracts.notification.NotificationListReply.getDefaultInstance()))
              .setSchemaDescriptor(new NotificationQueryMethodDescriptorSupplier("ListNotifications"))
              .build();
        }
      }
    }
    return getListNotificationsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.clinic.contracts.notification.StatsRequest,
      com.clinic.contracts.notification.StatsReply> getGetNotificationStatsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetNotificationStats",
      requestType = com.clinic.contracts.notification.StatsRequest.class,
      responseType = com.clinic.contracts.notification.StatsReply.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.clinic.contracts.notification.StatsRequest,
      com.clinic.contracts.notification.StatsReply> getGetNotificationStatsMethod() {
    io.grpc.MethodDescriptor<com.clinic.contracts.notification.StatsRequest, com.clinic.contracts.notification.StatsReply> getGetNotificationStatsMethod;
    if ((getGetNotificationStatsMethod = NotificationQueryGrpc.getGetNotificationStatsMethod) == null) {
      synchronized (NotificationQueryGrpc.class) {
        if ((getGetNotificationStatsMethod = NotificationQueryGrpc.getGetNotificationStatsMethod) == null) {
          NotificationQueryGrpc.getGetNotificationStatsMethod = getGetNotificationStatsMethod =
              io.grpc.MethodDescriptor.<com.clinic.contracts.notification.StatsRequest, com.clinic.contracts.notification.StatsReply>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetNotificationStats"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.clinic.contracts.notification.StatsRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.clinic.contracts.notification.StatsReply.getDefaultInstance()))
              .setSchemaDescriptor(new NotificationQueryMethodDescriptorSupplier("GetNotificationStats"))
              .build();
        }
      }
    }
    return getGetNotificationStatsMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static NotificationQueryStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<NotificationQueryStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<NotificationQueryStub>() {
        @java.lang.Override
        public NotificationQueryStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new NotificationQueryStub(channel, callOptions);
        }
      };
    return NotificationQueryStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static NotificationQueryBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<NotificationQueryBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<NotificationQueryBlockingStub>() {
        @java.lang.Override
        public NotificationQueryBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new NotificationQueryBlockingStub(channel, callOptions);
        }
      };
    return NotificationQueryBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static NotificationQueryFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<NotificationQueryFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<NotificationQueryFutureStub>() {
        @java.lang.Override
        public NotificationQueryFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new NotificationQueryFutureStub(channel, callOptions);
        }
      };
    return NotificationQueryFutureStub.newStub(factory, channel);
  }

  /**
   * <pre>
   * Дані, якими володіє notification-service. Сервіс clinic-service лише запитує їх.
   * </pre>
   */
  public interface AsyncService {

    /**
     * <pre>
     * Останнє сповіщення по запису на прийом. Якщо сповіщень немає, статус NOT_FOUND.
     * </pre>
     */
    default void getLatestNotification(com.clinic.contracts.notification.AppointmentRequest request,
        io.grpc.stub.StreamObserver<com.clinic.contracts.notification.NotificationReply> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetLatestNotificationMethod(), responseObserver);
    }

    /**
     * <pre>
     * Уся історія сповіщень по запису на прийом (порожній список, якщо їх немає).
     * </pre>
     */
    default void listNotifications(com.clinic.contracts.notification.AppointmentRequest request,
        io.grpc.stub.StreamObserver<com.clinic.contracts.notification.NotificationListReply> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getListNotificationsMethod(), responseObserver);
    }

    /**
     * <pre>
     * Зведена статистика сповіщень.
     * </pre>
     */
    default void getNotificationStats(com.clinic.contracts.notification.StatsRequest request,
        io.grpc.stub.StreamObserver<com.clinic.contracts.notification.StatsReply> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetNotificationStatsMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service NotificationQuery.
   * <pre>
   * Дані, якими володіє notification-service. Сервіс clinic-service лише запитує їх.
   * </pre>
   */
  public static abstract class NotificationQueryImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return NotificationQueryGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service NotificationQuery.
   * <pre>
   * Дані, якими володіє notification-service. Сервіс clinic-service лише запитує їх.
   * </pre>
   */
  public static final class NotificationQueryStub
      extends io.grpc.stub.AbstractAsyncStub<NotificationQueryStub> {
    private NotificationQueryStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected NotificationQueryStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new NotificationQueryStub(channel, callOptions);
    }

    /**
     * <pre>
     * Останнє сповіщення по запису на прийом. Якщо сповіщень немає, статус NOT_FOUND.
     * </pre>
     */
    public void getLatestNotification(com.clinic.contracts.notification.AppointmentRequest request,
        io.grpc.stub.StreamObserver<com.clinic.contracts.notification.NotificationReply> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetLatestNotificationMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Уся історія сповіщень по запису на прийом (порожній список, якщо їх немає).
     * </pre>
     */
    public void listNotifications(com.clinic.contracts.notification.AppointmentRequest request,
        io.grpc.stub.StreamObserver<com.clinic.contracts.notification.NotificationListReply> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getListNotificationsMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Зведена статистика сповіщень.
     * </pre>
     */
    public void getNotificationStats(com.clinic.contracts.notification.StatsRequest request,
        io.grpc.stub.StreamObserver<com.clinic.contracts.notification.StatsReply> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetNotificationStatsMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service NotificationQuery.
   * <pre>
   * Дані, якими володіє notification-service. Сервіс clinic-service лише запитує їх.
   * </pre>
   */
  public static final class NotificationQueryBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<NotificationQueryBlockingStub> {
    private NotificationQueryBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected NotificationQueryBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new NotificationQueryBlockingStub(channel, callOptions);
    }

    /**
     * <pre>
     * Останнє сповіщення по запису на прийом. Якщо сповіщень немає, статус NOT_FOUND.
     * </pre>
     */
    public com.clinic.contracts.notification.NotificationReply getLatestNotification(com.clinic.contracts.notification.AppointmentRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetLatestNotificationMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Уся історія сповіщень по запису на прийом (порожній список, якщо їх немає).
     * </pre>
     */
    public com.clinic.contracts.notification.NotificationListReply listNotifications(com.clinic.contracts.notification.AppointmentRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getListNotificationsMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Зведена статистика сповіщень.
     * </pre>
     */
    public com.clinic.contracts.notification.StatsReply getNotificationStats(com.clinic.contracts.notification.StatsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetNotificationStatsMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service NotificationQuery.
   * <pre>
   * Дані, якими володіє notification-service. Сервіс clinic-service лише запитує їх.
   * </pre>
   */
  public static final class NotificationQueryFutureStub
      extends io.grpc.stub.AbstractFutureStub<NotificationQueryFutureStub> {
    private NotificationQueryFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected NotificationQueryFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new NotificationQueryFutureStub(channel, callOptions);
    }

    /**
     * <pre>
     * Останнє сповіщення по запису на прийом. Якщо сповіщень немає, статус NOT_FOUND.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.clinic.contracts.notification.NotificationReply> getLatestNotification(
        com.clinic.contracts.notification.AppointmentRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetLatestNotificationMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Уся історія сповіщень по запису на прийом (порожній список, якщо їх немає).
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.clinic.contracts.notification.NotificationListReply> listNotifications(
        com.clinic.contracts.notification.AppointmentRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getListNotificationsMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Зведена статистика сповіщень.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.clinic.contracts.notification.StatsReply> getNotificationStats(
        com.clinic.contracts.notification.StatsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetNotificationStatsMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_GET_LATEST_NOTIFICATION = 0;
  private static final int METHODID_LIST_NOTIFICATIONS = 1;
  private static final int METHODID_GET_NOTIFICATION_STATS = 2;

  private static final class MethodHandlers<Req, Resp> implements
      io.grpc.stub.ServerCalls.UnaryMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ServerStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ClientStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.BidiStreamingMethod<Req, Resp> {
    private final AsyncService serviceImpl;
    private final int methodId;

    MethodHandlers(AsyncService serviceImpl, int methodId) {
      this.serviceImpl = serviceImpl;
      this.methodId = methodId;
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public void invoke(Req request, io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        case METHODID_GET_LATEST_NOTIFICATION:
          serviceImpl.getLatestNotification((com.clinic.contracts.notification.AppointmentRequest) request,
              (io.grpc.stub.StreamObserver<com.clinic.contracts.notification.NotificationReply>) responseObserver);
          break;
        case METHODID_LIST_NOTIFICATIONS:
          serviceImpl.listNotifications((com.clinic.contracts.notification.AppointmentRequest) request,
              (io.grpc.stub.StreamObserver<com.clinic.contracts.notification.NotificationListReply>) responseObserver);
          break;
        case METHODID_GET_NOTIFICATION_STATS:
          serviceImpl.getNotificationStats((com.clinic.contracts.notification.StatsRequest) request,
              (io.grpc.stub.StreamObserver<com.clinic.contracts.notification.StatsReply>) responseObserver);
          break;
        default:
          throw new AssertionError();
      }
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public io.grpc.stub.StreamObserver<Req> invoke(
        io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        default:
          throw new AssertionError();
      }
    }
  }

  public static final io.grpc.ServerServiceDefinition bindService(AsyncService service) {
    return io.grpc.ServerServiceDefinition.builder(getServiceDescriptor())
        .addMethod(
          getGetLatestNotificationMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.clinic.contracts.notification.AppointmentRequest,
              com.clinic.contracts.notification.NotificationReply>(
                service, METHODID_GET_LATEST_NOTIFICATION)))
        .addMethod(
          getListNotificationsMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.clinic.contracts.notification.AppointmentRequest,
              com.clinic.contracts.notification.NotificationListReply>(
                service, METHODID_LIST_NOTIFICATIONS)))
        .addMethod(
          getGetNotificationStatsMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.clinic.contracts.notification.StatsRequest,
              com.clinic.contracts.notification.StatsReply>(
                service, METHODID_GET_NOTIFICATION_STATS)))
        .build();
  }

  private static abstract class NotificationQueryBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    NotificationQueryBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return com.clinic.contracts.notification.NotificationProto.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("NotificationQuery");
    }
  }

  private static final class NotificationQueryFileDescriptorSupplier
      extends NotificationQueryBaseDescriptorSupplier {
    NotificationQueryFileDescriptorSupplier() {}
  }

  private static final class NotificationQueryMethodDescriptorSupplier
      extends NotificationQueryBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final java.lang.String methodName;

    NotificationQueryMethodDescriptorSupplier(java.lang.String methodName) {
      this.methodName = methodName;
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.MethodDescriptor getMethodDescriptor() {
      return getServiceDescriptor().findMethodByName(methodName);
    }
  }

  private static volatile io.grpc.ServiceDescriptor serviceDescriptor;

  public static io.grpc.ServiceDescriptor getServiceDescriptor() {
    io.grpc.ServiceDescriptor result = serviceDescriptor;
    if (result == null) {
      synchronized (NotificationQueryGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new NotificationQueryFileDescriptorSupplier())
              .addMethod(getGetLatestNotificationMethod())
              .addMethod(getListNotificationsMethod())
              .addMethod(getGetNotificationStatsMethod())
              .build();
        }
      }
    }
    return result;
  }
}
