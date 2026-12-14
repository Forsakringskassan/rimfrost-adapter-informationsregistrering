package se.fk.rimfrost.adapter.informationsregistrering;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.http.Fault;
import com.github.tomakehurst.wiremock.matching.UrlPattern;
import io.quarkus.test.component.QuarkusComponentTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se.fk.rimfrost.adapter.informationsregistrering.adapter.InformationsregistreringAdapter;
import se.fk.rimfrost.adapter.informationsregistrering.adapter.InformationsregistreringMapper;
import se.fk.rimfrost.adapter.informationsregistrering.dto.ImmutableInkomstAvKapital;
import se.fk.rimfrost.adapter.informationsregistrering.dto.ImmutableInkomstPatch;
import se.fk.rimfrost.adapter.informationsregistrering.dto.ImmutableNyInkomstAvKapital;
import se.fk.rimfrost.adapter.informationsregistrering.dto.ImmutableNyInkomstAvTjanst;
import se.fk.rimfrost.adapter.informationsregistrering.dto.ImmutableNyPeriodisering;
import se.fk.rimfrost.adapter.informationsregistrering.dto.ImmutablePeriodiseringPatch;
import se.fk.rimfrost.adapter.informationsregistrering.exception.InformationsregistreringException;
import se.fk.rimfrost.adapter.informationsregistrering.exception.InformationsregistreringException.ErrorType;
import java.time.LocalDate;
import java.util.UUID;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.anyUrl;
import static com.github.tomakehurst.wiremock.client.WireMock.any;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.patch;
import static com.github.tomakehurst.wiremock.client.WireMock.patchRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static se.fk.rimfrost.adapter.informationsregistrering.TestData.HANDELSE_JSON;
import static se.fk.rimfrost.adapter.informationsregistrering.TestData.INDIVID_ID;
import static se.fk.rimfrost.adapter.informationsregistrering.TestData.INDIVID_JSON;
import static se.fk.rimfrost.adapter.informationsregistrering.TestData.INKOMST_AV_TJANST_JSON;
import static se.fk.rimfrost.adapter.informationsregistrering.TestData.INKOMST_KAPITAL_ID;
import static se.fk.rimfrost.adapter.informationsregistrering.TestData.INKOMST_TJANST_ID;
import static se.fk.rimfrost.adapter.informationsregistrering.TestData.PERIODISERING_ID;
import static se.fk.rimfrost.adapter.informationsregistrering.TestData.PERIODISERING_JSON;

@QuarkusComponentTest(value = InformationsregistreringMapper.class)
public class InformationsregistreringAdapterTest
{
   private static final String INDIVID_PATH = "/individ/" + INDIVID_ID;

   private static final String INKOMST_PATH = INDIVID_PATH + "/inkomst";

   private static final String PERIODISERING_PATH = INKOMST_PATH + "/" + INKOMST_TJANST_ID + "/periodisering";

   private static WireMockServer server;

   @Inject
   InformationsregistreringAdapter adapter;

   @BeforeAll
   public static void setup()
   {
      server = new WireMockServer(options().dynamicPort());
      server.start();
   }

   @AfterAll
   public static void teardown()
   {
      if (server != null)
      {
         server.stop();
      }
   }

   @BeforeEach
   void resetStubs()
   {
      server.resetAll();
   }

   // ---------------------
   // Individ
   // ---------------------

   @Test
   public void should_read_individ_with_all_inkomsttyper() throws InformationsregistreringException
   {
      stubJson(get(urlPathEqualTo(INDIVID_PATH)), 200, INDIVID_JSON);

      var individ = adapter.readIndivid(server.baseUrl(), INDIVID_ID);

      assertEquals(TestData.createIndivid(), individ);
   }

   @Test
   public void should_ignore_unknown_property_during_read_individ() throws InformationsregistreringException
   {
      var jsonWithUnknownProperty = INDIVID_JSON.replaceFirst("\\{", "{ \"okantFalt\": \"x\",");
      stubJson(get(urlPathEqualTo(INDIVID_PATH)), 200, jsonWithUnknownProperty);

      var individ = adapter.readIndivid(server.baseUrl(), INDIVID_ID);

      assertEquals(TestData.createIndivid(), individ);
   }

   @Test
   public void should_throw_with_error_type_bad_request_on_status_400_during_read_individ()
   {
      server.stubFor(get(urlPathEqualTo(INDIVID_PATH)).willReturn(aResponse().withStatus(400)));
      assertErrorType(ErrorType.BAD_REQUEST, () -> adapter.readIndivid(server.baseUrl(), INDIVID_ID));
   }

   @Test
   public void should_throw_with_error_type_not_found_on_status_404_during_read_individ()
   {
      server.stubFor(get(urlPathEqualTo(INDIVID_PATH)).willReturn(aResponse().withStatus(404)));
      assertErrorType(ErrorType.NOT_FOUND, () -> adapter.readIndivid(server.baseUrl(), INDIVID_ID));
   }

   @Test
   public void should_throw_with_error_type_unexpected_error_on_status_500_during_read_individ()
   {
      server.stubFor(get(urlPathEqualTo(INDIVID_PATH)).willReturn(aResponse().withStatus(500)));
      assertErrorType(ErrorType.UNEXPECTED_ERROR, () -> adapter.readIndivid(server.baseUrl(), INDIVID_ID));
   }

   @Test
   public void should_throw_with_error_type_service_unavailable_on_connection_reset_during_read_individ()
   {
      server.stubFor(get(urlPathEqualTo(INDIVID_PATH))
            .willReturn(aResponse().withFault(Fault.CONNECTION_RESET_BY_PEER)));
      assertErrorType(ErrorType.SERVICE_UNAVAILABLE, () -> adapter.readIndivid(server.baseUrl(), INDIVID_ID));
   }

   @Test
   public void should_throw_with_error_type_unexpected_error_on_status_200_and_null_response_during_read_individ()
   {
      server.stubFor(get(urlPathEqualTo(INDIVID_PATH)).willReturn(aResponse().withStatus(200).withBody((String) null)));
      assertErrorType(ErrorType.UNEXPECTED_ERROR, () -> adapter.readIndivid(server.baseUrl(), INDIVID_ID));
   }

   // ---------------------
   // Inkomst
   // ---------------------

   @Test
   public void should_create_inkomst_and_send_typ_once_with_iso_dates() throws InformationsregistreringException
   {
      server.stubFor(post(urlPathEqualTo(INKOMST_PATH)).willReturn(aResponse()
            .withStatus(201)
            .withHeader("Content-Type", "application/json")
            .withBody(INKOMST_AV_TJANST_JSON)));
      var nyInkomst = ImmutableNyInkomstAvTjanst.builder()
            .belopp(420000.0)
            .datum(LocalDate.parse("2026-01-25"))
            .from(LocalDate.parse("2026-01-01"))
            .beskrivning("Lön")
            .build();

      var inkomst = adapter.createInkomst(server.baseUrl(), INDIVID_ID, nyInkomst, TestData.createHandelse());

      assertEquals(TestData.createInkomstAvTjanst(), inkomst);
      server.verify(postRequestedFor(urlPathEqualTo(INKOMST_PATH)).withRequestBody(equalToJson("""
            {
              "inkomst": {
                "typ": "TJANST",
                "belopp": 420000.0,
                "datum": "2026-01-25",
                "from": "2026-01-01",
                "beskrivning": "Lön"
              },
              "informationsutbyteshandelse": %s
            }""".formatted(HANDELSE_JSON))));
      var rawBody = server.getAllServeEvents().getFirst().getRequest().getBodyAsString();
      assertEquals(1, rawBody.split("\"typ\"", -1).length - 1, "typ ska skickas exakt en gång: " + rawBody);
   }

   @Test
   public void should_map_created_inkomst_av_kapital() throws InformationsregistreringException
   {
      stubJson(post(urlPathEqualTo(INKOMST_PATH)), 201, """
            {
              "typ": "KAPITAL",
              "id": "22222222-2222-4222-8222-222222222222",
              "version": 1,
              "belopp": 1200.5,
              "datum": "2026-03-15",
              "from": "2026-03-15"
            }""");
      var nyInkomst = ImmutableNyInkomstAvKapital.builder()
            .belopp(1200.5)
            .datum(LocalDate.parse("2026-03-15"))
            .from(LocalDate.parse("2026-03-15"))
            .build();

      var inkomst = adapter.createInkomst(server.baseUrl(), INDIVID_ID, nyInkomst, TestData.createHandelse());

      assertEquals(ImmutableInkomstAvKapital.builder()
            .id(INKOMST_KAPITAL_ID)
            .version(1)
            .belopp(1200.5)
            .datum(LocalDate.parse("2026-03-15"))
            .from(LocalDate.parse("2026-03-15"))
            .build(), inkomst);
      server.verify(postRequestedFor(urlPathEqualTo(INKOMST_PATH))
            .withRequestBody(equalToJson("{\"inkomst\": {\"typ\": \"KAPITAL\"}}", true, true)));
   }

   @Test
   public void should_update_inkomst_and_omit_fields_not_set() throws InformationsregistreringException
   {
      var path = INKOMST_PATH + "/" + INKOMST_TJANST_ID;
      stubJson(patch(urlPathEqualTo(path)), 200, INKOMST_AV_TJANST_JSON);
      var inkomstPatch = ImmutableInkomstPatch.builder().belopp(420000.0).build();

      var inkomst = adapter.updateInkomst(server.baseUrl(), INDIVID_ID, INKOMST_TJANST_ID, inkomstPatch,
            TestData.createHandelse());

      assertEquals(TestData.createInkomstAvTjanst(), inkomst);
      server.verify(patchRequestedFor(urlPathEqualTo(path)).withRequestBody(equalToJson("""
            {
              "inkomst": { "belopp": 420000.0 },
              "informationsutbyteshandelse": %s
            }""".formatted(HANDELSE_JSON))));
   }

   @Test
   public void should_throw_with_error_type_not_found_on_status_404_during_update_inkomst()
   {
      server.stubFor(patch(urlPathEqualTo(INKOMST_PATH + "/" + INKOMST_TJANST_ID)).willReturn(aResponse().withStatus(404)));
      assertErrorType(ErrorType.NOT_FOUND, () -> adapter.updateInkomst(server.baseUrl(), INDIVID_ID, INKOMST_TJANST_ID,
            ImmutableInkomstPatch.builder().build(), TestData.createHandelse()));
   }

   // ---------------------
   // Periodisering
   // ---------------------

   @Test
   public void should_create_periodisering() throws InformationsregistreringException
   {
      stubJson(post(urlPathEqualTo(PERIODISERING_PATH)), 201, PERIODISERING_JSON);
      var nyPeriodisering = ImmutableNyPeriodisering.builder()
            .from(LocalDate.parse("2026-01-01"))
            .tom(LocalDate.parse("2026-01-31"))
            .summaForPeriod(35000.0)
            .build();

      var periodisering = adapter.createPeriodisering(server.baseUrl(), INDIVID_ID, INKOMST_TJANST_ID, nyPeriodisering,
            TestData.createHandelse());

      assertEquals(TestData.createPeriodisering(), periodisering);
      server.verify(postRequestedFor(urlPathEqualTo(PERIODISERING_PATH)).withRequestBody(equalToJson("""
            {
              "periodisering": { "from": "2026-01-01", "tom": "2026-01-31", "summaForPeriod": 35000.0 },
              "informationsutbyteshandelse": %s
            }""".formatted(HANDELSE_JSON))));
   }

   @Test
   public void should_throw_with_error_type_bad_request_on_status_400_during_create_periodisering()
   {
      server.stubFor(post(urlPathEqualTo(PERIODISERING_PATH)).willReturn(aResponse().withStatus(400)));
      var nyPeriodisering = ImmutableNyPeriodisering.builder()
            .from(LocalDate.parse("2026-01-01"))
            .tom(LocalDate.parse("2026-01-31"))
            .summaForPeriod(35000.0)
            .build();
      assertErrorType(ErrorType.BAD_REQUEST, () -> adapter.createPeriodisering(server.baseUrl(), INDIVID_ID,
            INKOMST_TJANST_ID, nyPeriodisering, TestData.createHandelse()));
   }

   @Test
   public void should_update_periodisering_and_omit_fields_not_set() throws InformationsregistreringException
   {
      var path = PERIODISERING_PATH + "/" + PERIODISERING_ID;
      stubJson(patch(urlPathEqualTo(path)), 200, PERIODISERING_JSON);
      var periodiseringPatch = ImmutablePeriodiseringPatch.builder().summaForPeriod(35000.0).build();

      var periodisering = adapter.updatePeriodisering(server.baseUrl(), INDIVID_ID, INKOMST_TJANST_ID, PERIODISERING_ID,
            periodiseringPatch, TestData.createHandelse());

      assertEquals(TestData.createPeriodisering(), periodisering);
      server.verify(patchRequestedFor(urlPathEqualTo(path)).withRequestBody(equalToJson("""
            {
              "periodisering": { "summaForPeriod": 35000.0 },
              "informationsutbyteshandelse": %s
            }""".formatted(HANDELSE_JSON))));
   }

   // ---------------------
   // Bas-url
   // ---------------------

   @Test
   public void should_throw_error_type_unexpected_error_on_null_base_url()
   {
      var exception = assertErrorType(ErrorType.UNEXPECTED_ERROR, () -> adapter.readIndivid(null, UUID.randomUUID()));
      assertTrue(exception.getMessage().matches("(?i).*null bas url stöds inte.*"));
   }

   @Test
   public void should_throw_error_type_unexpected_error_on_non_absolute_url()
   {
      var exception = assertErrorType(ErrorType.UNEXPECTED_ERROR,
            () -> adapter.readIndivid("localhost:80", UUID.randomUUID()));
      assertTrue(exception.getMessage().matches("(?i).*bas url måste vara en absolut http\\(s\\)-url.*"));
   }

   @Test
   public void should_throw_error_type_unexpected_error_on_malformed_url_syntax()
   {
      var exception = assertErrorType(ErrorType.UNEXPECTED_ERROR,
            () -> adapter.readIndivid("http:\\\\localhost:80", UUID.randomUUID()));
      assertTrue(exception.getMessage().matches("(?i).*oväntat fel vid skapande av informationsregistreringsklient.*"));
   }

   @Test
   public void should_not_call_service_when_base_url_is_invalid()
   {
      server.stubFor(any(anyUrl()).willReturn(aResponse().withStatus(200)));
      assertErrorType(ErrorType.UNEXPECTED_ERROR, () -> adapter.readIndivid(null, INDIVID_ID));
      assertEquals(0, server.getAllServeEvents().size());
   }

   private static void stubJson(com.github.tomakehurst.wiremock.client.MappingBuilder request, int status, String body)
   {
      server.stubFor(request.willReturn(aResponse()
            .withStatus(status)
            .withHeader("Content-Type", "application/json")
            .withBody(body)));
   }

   @FunctionalInterface
   private interface AdapterCall
   {
      void call() throws InformationsregistreringException;
   }

   private static InformationsregistreringException assertErrorType(ErrorType expected, AdapterCall call)
   {
      var exception = assertThrows(InformationsregistreringException.class, call::call);
      assertEquals(expected, exception.getErrorType());
      return exception;
   }
}
