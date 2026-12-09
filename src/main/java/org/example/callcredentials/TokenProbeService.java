package org.example.callcredentials;

import io.grpc.stub.StreamObserver;
import io.quarkus.grpc.GrpcService;

@GrpcService
public class TokenProbeService extends TokenProbeGrpc.TokenProbeImplBase {

  @Override
  public void checkAuthorization(ProbeRequest request, StreamObserver<ProbeResponse> responseObserver) {
    String authorization = AuthorizationServerInterceptor.AUTHORIZATION_CONTEXT_KEY.get();
    ProbeResponse response = ProbeResponse.newBuilder()
      .setAuthorizationHeaderPresent(authorization != null)
      .setBearerPrefixPresent(authorization != null && authorization.startsWith("Bearer "))
      .build();
    responseObserver.onNext(response);
    responseObserver.onCompleted();
  }
}
