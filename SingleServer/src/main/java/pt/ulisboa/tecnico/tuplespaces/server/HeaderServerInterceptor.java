package pt.ulisboa.tecnico.tuplespaces.server;

import io.grpc.Metadata;
import io.grpc.ServerCall;
import io.grpc.ServerCallHandler;
import io.grpc.ServerInterceptor;
import io.grpc.Context;
import io.grpc.Contexts;

public class HeaderServerInterceptor implements ServerInterceptor {

  static final Metadata.Key<String> DELAY1_KEY =
        Metadata.Key.of("delay1_key", Metadata.ASCII_STRING_MARSHALLER);
  
  public static final Context.Key<String> DELAY_CONTEXT_KEY = Context.key("delay1Context");

  @Override
  public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
      ServerCall<ReqT, RespT> call,
      final Metadata requestHeaders,
      ServerCallHandler<ReqT, RespT> next) {
        
        String delay1 = requestHeaders.get(DELAY1_KEY);

        if (delay1 != null) {
          Context context = Context.current()
              .withValue(DELAY_CONTEXT_KEY, delay1);

          return Contexts.interceptCall(context, call, requestHeaders, next);
      }
        return next.startCall(call, requestHeaders);
  }
}
