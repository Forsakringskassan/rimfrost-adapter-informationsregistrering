package se.fk.rimfrost.adapter.informationsregistrering.model;

import jakarta.annotation.Nullable;
import org.immutables.value.Value;
import java.time.LocalDate;

/**
 * Fält som ska uppdateras på en inkomst. Fält som är null skickas inte och lämnas oförändrade i tjänsten.
 */
@Value.Immutable
public interface InkomstPatch
{
   @Nullable
   Double belopp();

   @Nullable
   LocalDate datum();

   @Nullable
   LocalDate from();

   @Nullable
   LocalDate tom();

   @Nullable
   String beskrivning();
}
