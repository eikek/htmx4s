package htmx4s.http4s.headers

import org.http4s.Header
import org.http4s.ParseFailure
import org.http4s.ParseResult
import org.typelevel.ci.CIString

import htmx4s.constants.HtmxRequestHeaders

/** HX-Request-Type request header.
  *
  * It is `full` if the target is the document body or elements are selected from the
  * response (`hx-select`), otherwise `partial`.
  */
enum HxRequestType:
  case Full
  case Partial

  lazy val render: String = productPrefix.toLowerCase

object HxRequestType:
  val name: CIString = CIString(HtmxRequestHeaders.hxRequestType)

  def parse(s: String): ParseResult[HxRequestType] =
    HxRequestType.values
      .find(_.render.equalsIgnoreCase(s.trim))
      .toRight(ParseFailure(s"Invalid $name header value", s))

  given Header[HxRequestType, Header.Single] =
    Header.create(name, _.render, parse)
