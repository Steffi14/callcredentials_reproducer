package org.example.callcredentials;

import io.grpc.Context;
import io.grpc.Contexts;
import io.grpc.Metadata;
import io.grpc.ServerCall;
import io.grpc.ServerCallHandler;
import io.grpc.ServerInterceptor;
import io.quarkus.grpc.GlobalInterceptor;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
@GlobalInterceptor
public class AuthorizationServerInterceptor implements ServerInterceptor {

  static final Context.Key<String> AUTHORIZATION_CONTEXT_KEY = Context.key("authorization");

  private static final Metadata.Key<String> AUTHORIZATION_HEADER =
    Metadata.Key.of("authorization", Metadata.ASCII_STRING_MARSHALLER);

  @Override
  public <RequestT, ResponseT> ServerCall.Listener<RequestT> interceptCall(
    ServerCall<RequestT, ResponseT> call,
    Metadata headers,
    ServerCallHandler<RequestT, ResponseT> next) {
    Context context = Context.current().withValue(AUTHORIZATION_CONTEXT_KEY, headers.get(AUTHORIZATION_HEADER));
    return Contexts.interceptCall(context, call, headers, next);
  }
}
