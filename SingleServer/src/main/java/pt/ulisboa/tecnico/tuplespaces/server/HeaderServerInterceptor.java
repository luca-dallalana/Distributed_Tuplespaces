package pt.ulisboa.tecnico.tuplespaces.server;

import io.grpc.Metadata;
import io.grpc.ServerCall;
import io.grpc.ServerCallHandler;
import io.grpc.ServerInterceptor;
import io.grpc.Context;
import io.grpc.Contexts;

public class HeaderServerInterceptor implements ServerInterceptor {

  static final Metadata.Key<String> DELAY1_KEY =
        Metadata.Key.of("delay1", Metadata.ASCII_STRING_MARSHALLER);
  static final Metadata.Key<String> DELAY2_KEY =
        Metadata.Key.of("delay2", Metadata.ASCII_STRING_MARSHALLER);
  static final Metadata.Key<String> DELAY3_KEY =
        Metadata.Key.of("delay3", Metadata.ASCII_STRING_MARSHALLER);

  public static final Context.Key<String> DELAY1_CONTEXT_KEY = Context.key("delay1Context");
  public static final Context.Key<String> DELAY2_CONTEXT_KEY = Context.key("delay2Context");
  public static final Context.Key<String> DELAY3_CONTEXT_KEY = Context.key("delay3Context");

  @Override
  public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
      ServerCall<ReqT, RespT> call,
      final Metadata requestHeaders,
      ServerCallHandler<ReqT, RespT> next) {
        
        String delay1 = requestHeaders.get(DELAY1_KEY);
        String delay2 = requestHeaders.get(DELAY2_KEY);
        String delay3 = requestHeaders.get(DELAY3_KEY);

        if (delay1 != null && delay2 != null && delay3 != null) {
          Context context = Context.current()
              .withValue(DELAY1_CONTEXT_KEY, delay1)
              .withValue(DELAY2_CONTEXT_KEY, delay2)
              .withValue(DELAY3_CONTEXT_KEY, delay3);

          return Contexts.interceptCall(context, call, requestHeaders, next);
      }
        return next.startCall(call, requestHeaders);
  }
}
