package software.ulpgc.presencia.application.ports;

public interface Deserializer<T> {

    T deserialize(String input);

}
