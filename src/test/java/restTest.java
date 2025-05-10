import com.fanap.restApi.restCall.*;
import org.apache.http.HttpHost;
import org.junit.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.client.RestTemplate;

@SpringBootTest
public class restTest {

	private RestApiBuilder restApi = new BasicRestApi();
	@Test
	public void doRest(){
		HttpHost host = new HttpHost("https://manaman-medicalrecord.sandpod.ir");
		RestTemplate restTemplate = restApi.build(host);

		RestClientBuilder restClient = new RestClient(restTemplate , host);

		restClient.create("/schema")
				.setQueryParam("medicalValueEntity","SYMPTOM")
				.setBearerAuth("802a0c93d64b4e89b8344a3c78f1a6b5.XzIwMjMxMA");
		String result = restClient.build(String.class);
		System.out.println(result);
	}
}
