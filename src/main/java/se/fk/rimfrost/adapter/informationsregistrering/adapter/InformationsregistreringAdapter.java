package se.fk.rimfrost.adapter.informationsregistrering.adapter;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Client;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.glassfish.jersey.apache5.connector.Apache5ConnectorProvider;
import org.glassfish.jersey.client.ClientConfig;
import org.glassfish.jersey.client.JerseyClientBuilder;
import org.glassfish.jersey.client.proxy.WebResourceFactory;
import se.fk.rimfrost.adapter.informationsregistrering.model.Individ;
import se.fk.rimfrost.adapter.informationsregistrering.model.Informationsutbyteshandelse;
import se.fk.rimfrost.adapter.informationsregistrering.model.Inkomst;
import se.fk.rimfrost.adapter.informationsregistrering.model.InkomstPatch;
import se.fk.rimfrost.adapter.informationsregistrering.model.NyInkomst;
import se.fk.rimfrost.adapter.informationsregistrering.model.NyPeriodisering;
import se.fk.rimfrost.adapter.informationsregistrering.model.Periodisering;
import se.fk.rimfrost.adapter.informationsregistrering.model.PeriodiseringPatch;
import se.fk.rimfrost.adapter.informationsregistrering.exception.InformationsregistreringException;
import se.fk.rimfrost.adapter.informationsregistrering.exception.InformationsregistreringException.ErrorType;
import se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.IndividControllerApi;
import se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.InkomstControllerApi;
import se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.PeriodiseringControllerApi;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Adapter för tjänsten Informationsregistrering.
 *
 * <p>Konfigureras via {@code informationsregistrering.api.base-url}.
 */
@ApplicationScoped
public class InformationsregistreringAdapter
{
   @ConfigProperty(name = "informationsregistrering.api.base-url")
   String baseUrl;

   @Inject
   InformationsregistreringMapper mapper;

   private Client client;

   private IndividControllerApi individClient;

   private InkomstControllerApi inkomstClient;

   private PeriodiseringControllerApi periodiseringClient;

   @PostConstruct
   void init()
   {
      ClientConfig clientConfig = new ClientConfig();
      clientConfig.connectorProvider(new Apache5ConnectorProvider());
      clientConfig.register(AdapterObjectMapperProvider.class);
      this.client = JerseyClientBuilder.createClient(clientConfig);

      var target = client.target(baseUrl);
      this.individClient = WebResourceFactory.newResource(IndividControllerApi.class, target);
      this.inkomstClient = WebResourceFactory.newResource(InkomstControllerApi.class, target);
      this.periodiseringClient = WebResourceFactory.newResource(PeriodiseringControllerApi.class, target);
   }

   @PreDestroy
   void destroy()
   {
      this.individClient = null;
      this.inkomstClient = null;
      this.periodiseringClient = null;
      if (this.client != null)
      {
         this.client.close();
         this.client = null;
      }
   }

   public Individ readIndivid(UUID individId) throws InformationsregistreringException
   {
      var beskrivning = "hämtning av individ med id: " + individId;
      var data = call(beskrivning, () -> individClient.getIndivid(individId));
      return mapper.toIndivid(data);
   }

   public Inkomst createInkomst(UUID individId, NyInkomst nyInkomst,
         Informationsutbyteshandelse informationsutbyteshandelse) throws InformationsregistreringException
   {
      var beskrivning = "skapande av inkomst för individ med id: " + individId;
      var request = mapper.toApiPostInkomstRequest(nyInkomst, informationsutbyteshandelse);
      var data = call(beskrivning, () -> inkomstClient.postInkomst(individId, request));
      return mapper.toInkomst(data);
   }

   public Inkomst updateInkomst(UUID individId, UUID inkomstId, InkomstPatch inkomstPatch,
         Informationsutbyteshandelse informationsutbyteshandelse) throws InformationsregistreringException
   {
      var beskrivning = "uppdatering av inkomst med id: " + inkomstId + " för individ med id: " + individId;
      var request = mapper.toApiPatchInkomstRequest(inkomstPatch, informationsutbyteshandelse);
      var data = call(beskrivning, () -> inkomstClient.patchInkomst(individId, inkomstId, request));
      return mapper.toInkomst(data);
   }

   public Periodisering createPeriodisering(UUID individId, UUID inkomstId, NyPeriodisering nyPeriodisering,
         Informationsutbyteshandelse informationsutbyteshandelse) throws InformationsregistreringException
   {
      var beskrivning = "skapande av periodisering för inkomst med id: " + inkomstId + " för individ med id: "
            + individId;
      var request = mapper.toApiPostPeriodiseringRequest(nyPeriodisering, informationsutbyteshandelse);
      var data = call(beskrivning, () -> periodiseringClient.postPeriodisering(individId, inkomstId, request));
      return mapper.toPeriodisering(data);
   }

   public Periodisering updatePeriodisering(UUID individId, UUID inkomstId, UUID periodiseringId,
         PeriodiseringPatch periodiseringPatch, Informationsutbyteshandelse informationsutbyteshandelse)
         throws InformationsregistreringException
   {
      var beskrivning = "uppdatering av periodisering med id: " + periodiseringId + " för inkomst med id: " + inkomstId
            + " för individ med id: " + individId;
      var request = mapper.toApiPatchPeriodiseringRequest(periodiseringPatch, informationsutbyteshandelse);
      var data = call(beskrivning,
            () -> periodiseringClient.patchPeriodisering(individId, inkomstId, periodiseringId, request));
      return mapper.toPeriodisering(data);
   }

   /**
    * Utför ett anrop mot tjänsten och översätter fel till {@link InformationsregistreringException}.
    */
   private <T> T call(String beskrivning, Supplier<T> apiCall) throws InformationsregistreringException
   {
      T response;
      try
      {
         response = apiCall.get();
      }
      catch (ProcessingException e)
      {
         throw serviceUnavailable(beskrivning, e);
      }
      catch (WebApplicationException e)
      {
         throw fromStatus(beskrivning, e);
      }

      if (response == null)
      {
         throw new InformationsregistreringException(ErrorType.UNEXPECTED_ERROR,
               "Oväntat fel vid " + beskrivning + ", response är null");
      }
      return response;
   }

   private static InformationsregistreringException serviceUnavailable(String beskrivning, ProcessingException e)
   {
      return new InformationsregistreringException(ErrorType.SERVICE_UNAVAILABLE,
            "Kunde inte nå informationsregistreringstjänsten vid " + beskrivning, e);
   }

   private static InformationsregistreringException fromStatus(String beskrivning, WebApplicationException e)
   {
      var status = e.getResponse().getStatus();
      switch (status)
      {
         case 404:
            return new InformationsregistreringException(ErrorType.NOT_FOUND, "Hittades inte vid " + beskrivning, e);
         case 400:
            return new InformationsregistreringException(ErrorType.BAD_REQUEST, "Felaktig förfrågan vid " + beskrivning, e);
         default:
            return new InformationsregistreringException(ErrorType.UNEXPECTED_ERROR,
                  "Oväntat fel vid " + beskrivning + ", status: " + status, e);
      }
   }
}
