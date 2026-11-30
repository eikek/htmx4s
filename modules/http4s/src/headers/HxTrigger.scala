package htmx4s.http4s.headers

import org.http4s.Header
import org.http4s.ParseResult
import org.typelevel.ci.CIString

import htmx4s.constants.HtmxResponseHeaders

/** HX-Trigger response header: triggers client side events after the swap.
  *
  * The value is either a comma separated list of event names or a JSON object mapping
  * event names to their details.
  */
final case class HxTrigger(value: String)

object HxTrigger:
  val name: CIString = CIString(HtmxResponseHeaders.hxTrigger)

  /** Triggers the given events (without any details). */
  def events(event: String, more: String*): HxTrigger =
    HxTrigger((event +: more).mkString(", "))

  given Header[HxTrigger, Header.Single] =
    Header.create(name, _.value, s => ParseResult.success(HxTrigger(s)))
