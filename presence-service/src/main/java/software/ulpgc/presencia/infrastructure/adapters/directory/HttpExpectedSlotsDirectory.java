package software.ulpgc.presencia.infrastructure.adapters.directory;

import software.ulpgc.presencia.application.model.ExpectedSlot;
import software.ulpgc.presencia.application.model.Punch;
import software.ulpgc.presencia.application.ports.Deserializer;
import software.ulpgc.presencia.application.ports.directory.ExpectedSlotsDirectory;

import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.List;

public class HttpExpectedSlotsDirectory implements ExpectedSlotsDirectory {

    private final String baseUrl;
    private final Deserializer<List<ExpectedSlot>> deserializer;
    private final ServiceClient client = new ServiceClient("schedule-service");

    public HttpExpectedSlotsDirectory(String baseUrl, Deserializer<List<ExpectedSlot>> deserializer) {
        this.baseUrl = baseUrl;
        this.deserializer = deserializer;
    }

    @Override
    public List<ExpectedSlot> slotsOf(String callerId, String organizationId, String personId, LocalDate date) {
        HttpResponse<String> response = client.get(baseUrl + "/organizations/" + organizationId + "/people/" + personId + "/expected-slots?date=" + date, callerId);
        if (response.statusCode() != 200)
            throw client.unexpected(response);
        return deserializer.deserialize(response.body());
    }
}
