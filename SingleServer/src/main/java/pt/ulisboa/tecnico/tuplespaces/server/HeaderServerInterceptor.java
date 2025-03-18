package pt.ulisboa.tecnico.tuplespaces.server;

import io.grpc.Metadata;
import io.grpc.ServerCall;
import io.grpc.ServerCallHandler;
import io.grpc.ServerInterceptor;
import io.grpc.Context;
import io.grpc.Contexts;

public class HeaderServerInterceptor implements ServerInterceptor {

  static final Metadata.Key<String> SERVER_DELAY_KEY =
      Metadata.Key.of("server_delay_key", Metadata.ASCII_STRING_MARSHALLER);
  public static final Context.Key<String> SERVER_HEADER_VALUE_CONTEXT_KEY = Context.key("contextKey");


  @Override
  public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
      ServerCall<ReqT, RespT> call,
      final Metadata requestHeaders,
      ServerCallHandler<ReqT, RespT> next) {
        
        String headerValue = requestHeaders.get(SERVER_DELAY_KEY);

        if (headerValue != null) {
          Context context = Context.current().withValue(SERVER_HEADER_VALUE_CONTEXT_KEY, headerValue);
          return Contexts.interceptCall(context, call, requestHeaders, next);
        }

        return next.startCall(call, requestHeaders);
  }
}
