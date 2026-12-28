package software.ulpgc.presencia.infrastructure.adapters.directory;

import software.ulpgc.presencia.application.model.Punch;
import software.ulpgc.presencia.application.ports.Deserializer;
import software.ulpgc.presencia.application.ports.directory.PunchDirectory;

import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.List;

public class HttpPunchDirectory implements PunchDirectory {

    private final String baseUrl;
    private final Deserializer<List<Punch>> deserializer;
    private final ServiceClient client = new ServiceClient("clock-service");
    public HttpPunchDirectory(String baseUrl, Deserializer<List<Punch>> deserializer) {
        this.baseUrl = baseUrl;
        this.deserializer = deserializer;
    }

    @Override
    public List<Punch> punchOf(String callerId, String organizationId, String personId, LocalDate from, LocalDate to) {
        HttpResponse<String> response = client.get(baseUrl + "/organizations/" + organizationId + "/people/" + personId + "/punches?from=" + from + "&to=" + to, callerId);
        if (response.statusCode() != 200)
            throw client.unexpected(response);
        return deserializer.deserialize(response.body());
    }
}
