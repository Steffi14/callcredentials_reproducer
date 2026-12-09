# Quarkus gRPC `CallCredentials` reproducer

This standalone project compares `withCallCredentials()` on the Quarkus Vert.x gRPC client with the previous Java gRPC client. The server reports only whether it received an `Authorization: Bearer ...` header; it never returns or logs the token.

Versions: Quarkus 3.40.2 and the Vert.x gRPC client resolved by its BOM.

Run from the repository root:

```sh
./gradlew -p reproducer test
```

The test passes when the Vert.x client does not send the header and the Java gRPC client does. To turn it into a regression expectation, change the first `assertFalse` to `assertTrue`; it should fail for the Vert.x client.
