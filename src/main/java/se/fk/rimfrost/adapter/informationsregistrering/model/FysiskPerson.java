package se.fk.rimfrost.adapter.informationsregistrering.model;

import org.immutables.value.Value;
import java.util.List;

@Value.Immutable
public interface FysiskPerson
{
   String pnr();

   String fornamn();

   String efternamn();

   String kon();

   List<Inkomst> inkomster();
}
