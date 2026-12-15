package se.fk.rimfrost.adapter.informationsregistrering.adapter;

import jakarta.enterprise.context.ApplicationScoped;
import se.fk.rimfrost.adapter.informationsregistrering.model.FysiskPerson;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutableFysiskPerson;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutableIndivid;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutableInkomstAvKapital;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutableInkomstAvNaringsverksamhet;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutableInkomstAvTjanst;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutablePeriodisering;
import se.fk.rimfrost.adapter.informationsregistrering.model.Individ;
import se.fk.rimfrost.adapter.informationsregistrering.model.Informationsutbyteshandelse;
import se.fk.rimfrost.adapter.informationsregistrering.model.Inkomst;
import se.fk.rimfrost.adapter.informationsregistrering.model.InkomstPatch;
import se.fk.rimfrost.adapter.informationsregistrering.model.NyInkomst;
import se.fk.rimfrost.adapter.informationsregistrering.model.NyInkomstAvKapital;
import se.fk.rimfrost.adapter.informationsregistrering.model.NyInkomstAvNaringsverksamhet;
import se.fk.rimfrost.adapter.informationsregistrering.model.NyInkomstAvTjanst;
import se.fk.rimfrost.adapter.informationsregistrering.model.NyPeriodisering;
import se.fk.rimfrost.adapter.informationsregistrering.model.Periodisering;
import se.fk.rimfrost.adapter.informationsregistrering.model.PeriodiseringPatch;
import se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.PatchInkomstRequest;
import se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.PatchPeriodiseringRequest;
import se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.PostInkomstRequest;
import se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.PostPeriodiseringRequest;
import java.util.List;

/**
 * Mappar mellan adapterns egna DTO:er och de genererade OpenAPI-modellerna. OpenAPI-modellerna har
 * samma namn som DTO:erna och skrivs därför ut med fullständigt paketnamn.
 */
@ApplicationScoped
public class InformationsregistreringMapper
{

   // ---------------------
   //
   // to API
   //
   // ---------------------

   public PostInkomstRequest toApiPostInkomstRequest(NyInkomst nyInkomst,
         Informationsutbyteshandelse informationsutbyteshandelse)
   {
      var request = new PostInkomstRequest();
      request.setInkomst(toApiNyInkomst(nyInkomst));
      request.setInformationsutbyteshandelse(toApiInformationsutbyteshandelse(informationsutbyteshandelse));
      return request;
   }

   public PatchInkomstRequest toApiPatchInkomstRequest(InkomstPatch inkomstPatch,
         Informationsutbyteshandelse informationsutbyteshandelse)
   {
      var request = new PatchInkomstRequest();
      request.setInkomst(toApiInkomstPatch(inkomstPatch));
      request.setInformationsutbyteshandelse(toApiInformationsutbyteshandelse(informationsutbyteshandelse));
      return request;
   }

   public PostPeriodiseringRequest toApiPostPeriodiseringRequest(NyPeriodisering nyPeriodisering,
         Informationsutbyteshandelse informationsutbyteshandelse)
   {
      var request = new PostPeriodiseringRequest();
      request.setPeriodisering(toApiNyPeriodisering(nyPeriodisering));
      request.setInformationsutbyteshandelse(toApiInformationsutbyteshandelse(informationsutbyteshandelse));
      return request;
   }

   public PatchPeriodiseringRequest toApiPatchPeriodiseringRequest(PeriodiseringPatch periodiseringPatch,
         Informationsutbyteshandelse informationsutbyteshandelse)
   {
      var request = new PatchPeriodiseringRequest();
      request.setPeriodisering(toApiPeriodiseringPatch(periodiseringPatch));
      request.setInformationsutbyteshandelse(toApiInformationsutbyteshandelse(informationsutbyteshandelse));
      return request;
   }

   private se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.NyInkomst toApiNyInkomst(
         NyInkomst nyInkomst)
   {
      se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.NyInkomst apiNyInkomst;
      if (nyInkomst instanceof NyInkomstAvTjanst)
      {
         apiNyInkomst = new se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.NyInkomstAvTjanst()
               .typ(se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.NyInkomst.TypEnum.TJANST);
      }
      else if (nyInkomst instanceof NyInkomstAvKapital)
      {
         apiNyInkomst = new se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.NyInkomstAvKapital()
               .typ(se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.NyInkomst.TypEnum.KAPITAL);
      }
      else if (nyInkomst instanceof NyInkomstAvNaringsverksamhet)
      {
         apiNyInkomst = new se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.NyInkomstAvNaringsverksamhet()
               .typ(se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.NyInkomst.TypEnum.NARINGSVERKSAMHET);
      }
      else
      {
         throw new IllegalArgumentException("Inkomst av typ " + nyInkomst.getClass().getSimpleName() + " stöds inte");
      }
      apiNyInkomst.setBelopp(nyInkomst.belopp());
      apiNyInkomst.setDatum(nyInkomst.datum());
      apiNyInkomst.setFrom(nyInkomst.from());
      apiNyInkomst.setTom(nyInkomst.tom());
      apiNyInkomst.setBeskrivning(nyInkomst.beskrivning());
      return apiNyInkomst;
   }

   private se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.InkomstPatch toApiInkomstPatch(
         InkomstPatch inkomstPatch)
   {
      var apiInkomstPatch = new se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.InkomstPatch();
      apiInkomstPatch.setBelopp(inkomstPatch.belopp());
      apiInkomstPatch.setDatum(inkomstPatch.datum());
      apiInkomstPatch.setFrom(inkomstPatch.from());
      apiInkomstPatch.setTom(inkomstPatch.tom());
      apiInkomstPatch.setBeskrivning(inkomstPatch.beskrivning());
      return apiInkomstPatch;
   }

   private se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.NyPeriodisering toApiNyPeriodisering(
         NyPeriodisering nyPeriodisering)
   {
      var apiNyPeriodisering = new se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.NyPeriodisering();
      apiNyPeriodisering.setFrom(nyPeriodisering.from());
      apiNyPeriodisering.setTom(nyPeriodisering.tom());
      apiNyPeriodisering.setSummaForPeriod(nyPeriodisering.summaForPeriod());
      return apiNyPeriodisering;
   }

   private se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.PeriodiseringPatch toApiPeriodiseringPatch(
         PeriodiseringPatch periodiseringPatch)
   {
      var apiPeriodiseringPatch = new se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.PeriodiseringPatch();
      apiPeriodiseringPatch.setFrom(periodiseringPatch.from());
      apiPeriodiseringPatch.setTom(periodiseringPatch.tom());
      apiPeriodiseringPatch.setSummaForPeriod(periodiseringPatch.summaForPeriod());
      return apiPeriodiseringPatch;
   }

   private se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.Informationsutbyteshandelse toApiInformationsutbyteshandelse(
         Informationsutbyteshandelse informationsutbyteshandelse)
   {
      var apiHandelse = new se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.Informationsutbyteshandelse();
      apiHandelse.setId(informationsutbyteshandelse.id());
      apiHandelse.setHandelsedatum(informationsutbyteshandelse.handelsedatum());
      apiHandelse.setHandelsestatus(informationsutbyteshandelse.handelsestatus());
      apiHandelse.setMottagare(informationsutbyteshandelse.mottagare());
      apiHandelse.setExternreferensId(informationsutbyteshandelse.externreferensId());
      apiHandelse.setUppgiftslamnandeTypId(informationsutbyteshandelse.uppgiftslamnandeTypId());
      apiHandelse.setKanaltypId(informationsutbyteshandelse.kanaltypId());
      apiHandelse.setOrsak(informationsutbyteshandelse.orsak());
      return apiHandelse;
   }

   // ---------------------
   //
   // to DTO
   //
   // ---------------------

   public Individ toIndivid(
         se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.Individ apiIndivid)
   {
      return ImmutableIndivid.builder()
            .id(apiIndivid.getId())
            .fysiskPerson(toFysiskPerson(apiIndivid.getFysiskPerson()))
            .build();
   }

   private FysiskPerson toFysiskPerson(
         se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.FysiskPerson apiFysiskPerson)
   {
      return ImmutableFysiskPerson.builder()
            .pnr(apiFysiskPerson.getPnr())
            .fornamn(apiFysiskPerson.getFornamn())
            .efternamn(apiFysiskPerson.getEfternamn())
            .kon(apiFysiskPerson.getKon())
            .inkomster(nullToEmpty(apiFysiskPerson.getInkomster()).stream().map(this::toInkomst).toList())
            .build();
   }

   public Inkomst toInkomst(
         se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.Inkomst apiInkomst)
   {
      if (apiInkomst instanceof se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.InkomstAvTjanst apiTjanst)
      {
         return ImmutableInkomstAvTjanst.builder()
               .id(apiTjanst.getId())
               .version(apiTjanst.getVersion())
               .belopp(apiTjanst.getBelopp())
               .datum(apiTjanst.getDatum())
               .from(apiTjanst.getFrom())
               .tom(apiTjanst.getTom())
               .beskrivning(apiTjanst.getBeskrivning())
               .periodiseringar(nullToEmpty(apiTjanst.getPeriodiseringar()).stream().map(this::toPeriodisering).toList())
               .build();
      }
      if (apiInkomst instanceof se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.InkomstAvKapital apiKapital)
      {
         return ImmutableInkomstAvKapital.builder()
               .id(apiKapital.getId())
               .version(apiKapital.getVersion())
               .belopp(apiKapital.getBelopp())
               .datum(apiKapital.getDatum())
               .from(apiKapital.getFrom())
               .tom(apiKapital.getTom())
               .beskrivning(apiKapital.getBeskrivning())
               .build();
      }
      if (apiInkomst instanceof se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.InkomstAvNaringsverksamhet apiNaringsverksamhet)
      {
         return ImmutableInkomstAvNaringsverksamhet.builder()
               .id(apiNaringsverksamhet.getId())
               .version(apiNaringsverksamhet.getVersion())
               .belopp(apiNaringsverksamhet.getBelopp())
               .datum(apiNaringsverksamhet.getDatum())
               .from(apiNaringsverksamhet.getFrom())
               .tom(apiNaringsverksamhet.getTom())
               .beskrivning(apiNaringsverksamhet.getBeskrivning())
               .build();
      }
      throw new IllegalArgumentException("Inkomst av typ " + apiInkomst.getTyp() + " stöds inte");
   }

   public Periodisering toPeriodisering(
         se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.Periodisering apiPeriodisering)
   {
      return ImmutablePeriodisering.builder()
            .id(apiPeriodisering.getId())
            .version(apiPeriodisering.getVersion())
            .from(apiPeriodisering.getFrom())
            .tom(apiPeriodisering.getTom())
            .summaForPeriod(apiPeriodisering.getSummaForPeriod())
            .build();
   }

   private static <T> List<T> nullToEmpty(List<T> list)
   {
      return list == null ? List.of() : list;
   }
}
