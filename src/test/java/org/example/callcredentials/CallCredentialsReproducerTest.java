package org.example.callcredentials;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.grpc.CallCredentials;
import io.grpc.Metadata;
import io.quarkus.grpc.GrpcClient;
import io.quarkus.test.junit.QuarkusTest;
import java.util.concurrent.Executor;
import org.junit.jupiter.api.Test;

@QuarkusTest
class CallCredentialsReproducerTest {

  private static final Metadata.Key<String> AUTHORIZATION_HEADER =
    Metadata.Key.of("authorization", Metadata.ASCII_STRING_MARSHALLER);

  @GrpcClient("vertx")
  TokenProbeGrpc.TokenProbeBlockingStub vertxClient;

  @GrpcClient("java")
  TokenProbeGrpc.TokenProbeBlockingStub javaClient;

  @Test
  void comparesCallCredentialsAcrossClientImplementations() {
    CallCredentials credentials = new CallCredentials() {
      @Override
      public void applyRequestMetadata(RequestInfo requestInfo, Executor appExecutor, MetadataApplier applier) {
        appExecutor.execute(() -> {
          Metadata headers = new Metadata();
          headers.put(AUTHORIZATION_HEADER, "Bearer reproducer-token");
          applier.apply(headers);
        });
      }
    };
    ProbeRequest request = ProbeRequest.newBuilder().setProbe("call-credentials").build();

    ProbeResponse vertxResponse = vertxClient.withCallCredentials(credentials).checkAuthorization(request);
    ProbeResponse javaResponse = javaClient.withCallCredentials(credentials).checkAuthorization(request);

    assertFalse(vertxResponse.getAuthorizationHeaderPresent(),
      "The Vert.x gRPC client should expose the CallCredentials behavior under investigation");
    assertTrue(javaResponse.getAuthorizationHeaderPresent(),
      "The Java gRPC client should attach the Authorization header from CallCredentials");
    assertTrue(javaResponse.getBearerPrefixPresent());
  }
}
