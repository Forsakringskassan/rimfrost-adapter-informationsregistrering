package se.fk.rimfrost.adapter.informationsregistrering;

import org.junit.jupiter.api.Test;
import se.fk.rimfrost.adapter.informationsregistrering.adapter.InformationsregistreringMapper;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutableInkomstPatch;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutableNyInkomstAvKapital;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutableNyInkomstAvNaringsverksamhet;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutableNyInkomstAvTjanst;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutablePeriodiseringPatch;
import se.fk.rimfrost.adapter.informationsregistrering.model.NyInkomst;
import se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.Inkomst;
import se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.InkomstAvTjanst;
import se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.NyInkomstAvKapital;
import se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.NyInkomstAvNaringsverksamhet;
import se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.NyInkomstAvTjanst;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class InformationsregistreringMapperTest
{
   private final InformationsregistreringMapper mapper = new InformationsregistreringMapper();

   @Test
   public void should_map_ny_inkomst_av_tjanst_to_api_subtype_with_typ()
   {
      var apiInkomst = toApiNyInkomst(ImmutableNyInkomstAvTjanst.builder()
            .belopp(100.0)
            .datum(LocalDate.parse("2026-01-25"))
            .from(LocalDate.parse("2026-01-01"))
            .tom(LocalDate.parse("2026-01-31"))
            .beskrivning("Lön")
            .build());

      assertInstanceOf(NyInkomstAvTjanst.class, apiInkomst);
      assertEquals(se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.NyInkomst.TypEnum.TJANST,
            apiInkomst.getTyp());
      assertEquals(100.0, apiInkomst.getBelopp());
      assertEquals(LocalDate.parse("2026-01-25"), apiInkomst.getDatum());
      assertEquals(LocalDate.parse("2026-01-01"), apiInkomst.getFrom());
      assertEquals(LocalDate.parse("2026-01-31"), apiInkomst.getTom());
      assertEquals("Lön", apiInkomst.getBeskrivning());
   }

   @Test
   public void should_map_ny_inkomst_av_kapital_to_api_subtype_with_typ()
   {
      var apiInkomst = toApiNyInkomst(ImmutableNyInkomstAvKapital.builder()
            .belopp(1.0)
            .datum(LocalDate.parse("2026-01-01"))
            .from(LocalDate.parse("2026-01-01"))
            .build());

      assertInstanceOf(NyInkomstAvKapital.class, apiInkomst);
      assertEquals(se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.NyInkomst.TypEnum.KAPITAL,
            apiInkomst.getTyp());
      assertNull(apiInkomst.getTom());
      assertNull(apiInkomst.getBeskrivning());
   }

   @Test
   public void should_map_ny_inkomst_av_naringsverksamhet_to_api_subtype_with_typ()
   {
      var apiInkomst = toApiNyInkomst(ImmutableNyInkomstAvNaringsverksamhet.builder()
            .belopp(1.0)
            .datum(LocalDate.parse("2026-01-01"))
            .from(LocalDate.parse("2026-01-01"))
            .build());

      assertInstanceOf(NyInkomstAvNaringsverksamhet.class, apiInkomst);
      assertEquals(
            se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.NyInkomst.TypEnum.NARINGSVERKSAMHET,
            apiInkomst.getTyp());
   }

   @Test
   public void should_leave_unset_patch_fields_null()
   {
      var inkomstRequest = mapper.toApiPatchInkomstRequest(ImmutableInkomstPatch.builder()
            .tom(LocalDate.parse("2026-06-30"))
            .build(), TestData.createHandelse());
      var inkomstPatch = inkomstRequest.getInkomst();
      assertEquals(LocalDate.parse("2026-06-30"), inkomstPatch.getTom());
      assertNull(inkomstPatch.getBelopp());
      assertNull(inkomstPatch.getDatum());
      assertNull(inkomstPatch.getFrom());
      assertNull(inkomstPatch.getBeskrivning());

      var periodiseringRequest = mapper.toApiPatchPeriodiseringRequest(ImmutablePeriodiseringPatch.builder()
            .from(LocalDate.parse("2026-02-01"))
            .build(), TestData.createHandelse());
      var periodiseringPatch = periodiseringRequest.getPeriodisering();
      assertEquals(LocalDate.parse("2026-02-01"), periodiseringPatch.getFrom());
      assertNull(periodiseringPatch.getTom());
      assertNull(periodiseringPatch.getSummaForPeriod());
   }

   @Test
   public void should_map_informationsutbyteshandelse()
   {
      var handelse = TestData.createHandelse();
      var apiHandelse = mapper.toApiPatchInkomstRequest(ImmutableInkomstPatch.builder().build(), handelse)
            .getInformationsutbyteshandelse();

      assertEquals(handelse.id(), apiHandelse.getId());
      assertEquals(handelse.handelsedatum(), apiHandelse.getHandelsedatum());
      assertEquals(handelse.handelsestatus(), apiHandelse.getHandelsestatus());
      assertEquals(handelse.mottagare(), apiHandelse.getMottagare());
      assertEquals(handelse.externreferensId(), apiHandelse.getExternreferensId());
      assertEquals(handelse.uppgiftslamnandeTypId(), apiHandelse.getUppgiftslamnandeTypId());
      assertEquals(handelse.kanaltypId(), apiHandelse.getKanaltypId());
      assertEquals(handelse.orsak(), apiHandelse.getOrsak());
   }

   @Test
   public void should_reject_api_inkomst_without_known_subtype()
   {
      var apiInkomst = new Inkomst(Inkomst.TypEnum.KAPITAL, UUID.randomUUID(), 1, 1.0,
            LocalDate.parse("2026-01-01"), LocalDate.parse("2026-01-01"));

      assertThrows(IllegalArgumentException.class, () -> mapper.toInkomst(apiInkomst));
   }

   @Test
   public void should_map_missing_periodiseringar_to_empty_list()
   {
      var apiInkomst = new InkomstAvTjanst(null, Inkomst.TypEnum.TJANST, UUID.randomUUID(), 1, 100.0,
            LocalDate.parse("2026-01-25"), LocalDate.parse("2026-01-01"));
      assertNull(apiInkomst.getPeriodiseringar());

      var inkomst = assertInstanceOf(se.fk.rimfrost.adapter.informationsregistrering.model.InkomstAvTjanst.class,
            mapper.toInkomst(apiInkomst));

      assertEquals(List.of(), inkomst.periodiseringar());
   }

   private se.fk.rimfrost.informationsregistrering.jaxrsspec.controllers.generatedsource.model.NyInkomst toApiNyInkomst(
         NyInkomst nyInkomst)
   {
      return mapper.toApiPostInkomstRequest(nyInkomst, TestData.createHandelse()).getInkomst();
   }
}
