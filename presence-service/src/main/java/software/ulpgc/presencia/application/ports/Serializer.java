package software.ulpgc.presencia.application.ports;

public interface Serializer<T> {

    String serialize(T value);

}
