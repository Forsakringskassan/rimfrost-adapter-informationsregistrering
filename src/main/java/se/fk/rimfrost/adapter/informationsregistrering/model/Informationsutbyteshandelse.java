package se.fk.rimfrost.adapter.informationsregistrering.model;

import org.immutables.value.Value;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Informationsutbyteshändelsen som orsakade en ändring. Skickas med vid varje skapande och uppdatering.
 */
@Value.Immutable
public interface Informationsutbyteshandelse
{
   UUID id();

   OffsetDateTime handelsedatum();

   UUID handelsestatus();

   UUID mottagare();

   UUID externreferensId();

   UUID uppgiftslamnandeTypId();

   UUID kanaltypId();

   String orsak();
}
