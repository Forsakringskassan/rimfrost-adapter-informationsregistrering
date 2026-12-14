package se.fk.rimfrost.adapter.informationsregistrering.adapter;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Client;
import org.glassfish.jersey.apache5.connector.Apache5ConnectorProvider;
import org.glassfish.jersey.client.ClientConfig;
import org.glassfish.jersey.client.JerseyClientBuilder;
import org.glassfish.jersey.client.proxy.WebResourceFactory;
import se.fk.rimfrost.adapter.informationsregistrering.dto.Individ;
import se.fk.rimfrost.adapter.informationsregistrering.dto.Informationsutbyteshandelse;
import se.fk.rimfrost.adapter.informationsregistrering.dto.Inkomst;
import se.fk.rimfrost.adapter.informationsregistrering.dto.InkomstPatch;
import se.fk.rimfrost.adapter.informationsregistrering.dto.NyInkomst;
import se.fk.rimfrost.adapter.informationsregistrering.dto.NyPeriodisering;
import se.fk.rimfrost.adapter.informationsregistrering.dto.Periodisering;
import se.fk.rimfrost.adapter.informationsregistrering.dto.PeriodiseringPatch;
import se.fk.rimfrost.adapter.informationsregistrering.exception.InformationsregistreringException;
import se.fk.rimfrost.adapter.informationsregistrering.exception.InformationsregistreringException.ErrorType;
import se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.IndividControllerApi;
import se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.InkomstControllerApi;
import se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.PeriodiseringControllerApi;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.UUID;

@ApplicationScoped
public class InformationsregistreringAdapter
{
   private Client client;

   @Inject
   InformationsregistreringMapper mapper;

   @PostConstruct
   void init()
   {
      ClientConfig clientConfig = new ClientConfig();
      clientConfig.connectorProvider(new Apache5ConnectorProvider());
      clientConfig.register(AdapterObjectMapperProvider.class);
      this.client = JerseyClientBuilder.createClient(clientConfig);
   }

   @PreDestroy
   void destroy()
   {
      if (this.client != null)
      {
         this.client.close();
         this.client = null;
      }
   }

   public Individ readIndivid(String baseUrl, UUID individId) throws InformationsregistreringException
   {
      var beskrivning = "hämtning av individ med id: " + individId;
      var apiIndivid = call(beskrivning,
            () -> createClient(baseUrl, IndividControllerApi.class).getIndivid(individId));
      return mapper.toIndivid(apiIndivid);
   }

   public Inkomst createInkomst(String baseUrl, UUID individId, NyInkomst nyInkomst,
         Informationsutbyteshandelse informationsutbyteshandelse) throws InformationsregistreringException
   {
      var beskrivning = "skapande av inkomst för individ med id: " + individId;
      var request = mapper.toApiPostInkomstRequest(nyInkomst, informationsutbyteshandelse);
      var apiInkomst = call(beskrivning,
            () -> createClient(baseUrl, InkomstControllerApi.class).postInkomst(individId, request));
      return mapper.toInkomst(apiInkomst);
   }

   public Inkomst updateInkomst(String baseUrl, UUID individId, UUID inkomstId, InkomstPatch inkomstPatch,
         Informationsutbyteshandelse informationsutbyteshandelse) throws InformationsregistreringException
   {
      var beskrivning = "uppdatering av inkomst med id: " + inkomstId + " för individ med id: " + individId;
      var request = mapper.toApiPatchInkomstRequest(inkomstPatch, informationsutbyteshandelse);
      var apiInkomst = call(beskrivning,
            () -> createClient(baseUrl, InkomstControllerApi.class).patchInkomst(individId, inkomstId, request));
      return mapper.toInkomst(apiInkomst);
   }

   public Periodisering createPeriodisering(String baseUrl, UUID individId, UUID inkomstId,
         NyPeriodisering nyPeriodisering, Informationsutbyteshandelse informationsutbyteshandelse)
         throws InformationsregistreringException
   {
      var beskrivning = "skapande av periodisering för inkomst med id: " + inkomstId + " för individ med id: " + individId;
      var request = mapper.toApiPostPeriodiseringRequest(nyPeriodisering, informationsutbyteshandelse);
      var apiPeriodisering = call(beskrivning,
            () -> createClient(baseUrl, PeriodiseringControllerApi.class).postPeriodisering(individId, inkomstId, request));
      return mapper.toPeriodisering(apiPeriodisering);
   }

   public Periodisering updatePeriodisering(String baseUrl, UUID individId, UUID inkomstId, UUID periodiseringId,
         PeriodiseringPatch periodiseringPatch, Informationsutbyteshandelse informationsutbyteshandelse)
         throws InformationsregistreringException
   {
      var beskrivning = "uppdatering av periodisering med id: " + periodiseringId + " för inkomst med id: " + inkomstId
            + " för individ med id: " + individId;
      var request = mapper.toApiPatchPeriodiseringRequest(periodiseringPatch, informationsutbyteshandelse);
      var apiPeriodisering = call(beskrivning,
            () -> createClient(baseUrl, PeriodiseringControllerApi.class)
                  .patchPeriodisering(individId, inkomstId, periodiseringId, request));
      return mapper.toPeriodisering(apiPeriodisering);
   }

   @FunctionalInterface
   private interface ApiCall<T>
   {
      T call() throws InformationsregistreringException;
   }

   /**
    * Utför ett anrop mot tjänsten och översätter fel till {@link InformationsregistreringException}.
    */
   private <T> T call(String beskrivning, ApiCall<T> apiCall) throws InformationsregistreringException
   {
      T response;try{response=apiCall.call();}catch(ProcessingException e){throw new InformationsregistreringException(ErrorType.SERVICE_UNAVAILABLE,"Kunde inte nå informationsregistreringstjänsten vid "+beskrivning,e);}catch(WebApplicationException e){var status=e.getResponse().getStatus();throw switch(status){case 404->new InformationsregistreringException(ErrorType.NOT_FOUND,"Hittades inte vid "+beskrivning,e);case 400->new InformationsregistreringException(ErrorType.BAD_REQUEST,"Felaktig förfrågan vid "+beskrivning,e);default->new InformationsregistreringException(ErrorType.UNEXPECTED_ERROR,"Oväntat fel vid "+beskrivning+", status: "+status,e);};}

      if(response==null){throw new InformationsregistreringException(ErrorType.UNEXPECTED_ERROR,"Oväntat fel vid "+beskrivning+", response är null");}return response;
   }

   private <T> T createClient(String baseUrl, Class<T> apiClass) throws InformationsregistreringException
   {
      if (baseUrl == null)
      {
         throw new InformationsregistreringException(ErrorType.UNEXPECTED_ERROR,
               "Fel vid skapande av informationsregistreringsklient: Null bas url stöds inte");
      }

      try
      {
         var baseUri = new URI(baseUrl);

         if (!("http".equalsIgnoreCase(baseUri.getScheme()) || "https".equalsIgnoreCase(baseUri.getScheme()))
               || baseUri.getHost() == null)
         {
            throw new InformationsregistreringException(ErrorType.UNEXPECTED_ERROR,
                  "Fel vid skapande av informationsregistreringsklient: Bas url måste vara en absolut http(s)-url");
         }

         return WebResourceFactory.newResource(apiClass, client.target(baseUri));
      }
      catch (IllegalStateException | URISyntaxException ex)
      {
         throw new InformationsregistreringException(ErrorType.UNEXPECTED_ERROR,
               "Oväntat fel vid skapande av informationsregistreringsklient", ex);
      }
   }
}
