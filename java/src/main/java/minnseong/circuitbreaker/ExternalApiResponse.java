package minnseong.circuitbreaker;

public record ExternalApiResponse(String data, boolean fromFallback) {
}
