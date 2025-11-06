import com.example.openweather.api.OpenWeatherClient;
import com.example.openweather.api.OpenWeatherMode;
import com.example.openweather.core.OpenWeatherSdk;
import com.example.openweather.api.model.WeatherResponse;

public class ExamplePolling {
    public static void main(String[] args) throws InterruptedException {
        String apiKey = System.getenv("OPENWEATHER_API_KEY");
        OpenWeatherClient client = OpenWeatherSdk.getInstance(apiKey, OpenWeatherMode.POLLING);

        // Prime cache
        WeatherResponse w1 = client.getCurrentWeatherByCity("Paris");
        WeatherResponse w2 = client.getCurrentWeatherByCity("Berlin");
        System.out.println("Primed cities: " + w1.name + ", " + w2.name);

        // Subsequent calls are zero-latency once refreshed in background
        Thread.sleep(2000);
        WeatherResponse w3 = client.getCurrentWeatherByCity("Paris");
        System.out.println("Cached city: " + w3.name);

        client.close();
        OpenWeatherSdk.deleteInstance(apiKey);
    }
}


