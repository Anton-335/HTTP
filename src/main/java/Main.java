import  org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

public class Main {
    private static final String URL = "https://raw.githubusercontent.com/netology-code/jd-homeworks/master/http/task1/cats";

    public static void main(String[] args) {
        // Настройка HTTP-клиента
        CloseableHttpClient httpClient = HttpClientBuilder.create()
                .setDefaultRequestConfig(RequestConfig.custom()
                        .setConnectTimeout(5000)
                        .setSocketTimeout(30000)
                        .setRedirectsEnabled(false)
                        .build())
                .build();

        HttpGet request = new HttpGet(URL);

        try (CloseableHttpResponse response = httpClient.execute(request)) {
            // Чтение тела ответа
            InputStreamReader reader = new InputStreamReader(
                    response.getEntity().getContent(),
                    StandardCharsets.UTF_8
            );

            // Десериализация JSON в список объектов
            ObjectMapper mapper = new ObjectMapper();
            List<CatFact> facts = mapper.readValue(reader, new TypeReference<List<CatFact>>() {});

            // Фильтрация: только те, у кого upvotes != null (и, по смыслу, > 0 — но в задании сказано "не равно null")
            List<CatFact> filteredFacts = facts.stream()
                    .filter(fact -> fact.getUpvotes() != null)
                    .collect(Collectors.toList());

            // Вывод результата
            System.out.println("Факты о кошках с голосами (upvotes != null):");
            filteredFacts.forEach(System.out::println);

        } catch (IOException e) {
            System.err.println("Ошибка при выполнении запроса или обработке данных: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                httpClient.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
