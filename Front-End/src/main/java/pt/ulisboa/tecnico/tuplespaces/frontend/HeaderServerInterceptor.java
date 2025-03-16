package pt.ulisboa.tecnico.tuplespaces.frontend;

import io.grpc.Metadata;
import io.grpc.ServerCall;
import io.grpc.ServerCallHandler;
import io.grpc.ServerInterceptor;

public class HeaderServerInterceptor implements ServerInterceptor {

  static final Metadata.Key<String> DELAY_KEY =
      Metadata.Key.of("delay_key", Metadata.ASCII_STRING_MARSHALLER);

  @Override
  public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
      ServerCall<ReqT, RespT> call,
      final Metadata requestHeaders,
      ServerCallHandler<ReqT, RespT> next) {
        
        String headerValue = requestHeaders.get(DELAY_KEY);

        if (headerValue != null) {
          /* We found the expected header in the request message! */

          /* TO DO: do something with the header value. 
              For instance, save it in io.grpc.Context, so that the 
              invoked server method can access and use it. 
              See: https://grpc.github.io/grpc-java/javadoc/io/grpc/Context.html
          */
        }

        return next.startCall(call, requestHeaders);
  }
}
