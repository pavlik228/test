import com.example.openweather.api.OpenWeatherClient;
import com.example.openweather.api.OpenWeatherMode;
import com.example.openweather.core.OpenWeatherSdk;
import com.example.openweather.api.model.WeatherResponse;

public class ExampleOnDemand {
    public static void main(String[] args) {
        String apiKey = System.getenv("OPENWEATHER_API_KEY");
        OpenWeatherClient client = OpenWeatherSdk.getInstance(apiKey, OpenWeatherMode.ON_DEMAND);

        WeatherResponse w = client.getCurrentWeatherByCity("London");
        System.out.println("City=" + w.name + ", temp=" + (w.temperature != null ? w.temperature.temp : null));

        client.close();
        OpenWeatherSdk.deleteInstance(apiKey);
    }
}


