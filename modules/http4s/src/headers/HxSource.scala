package htmx4s.http4s.headers

import org.http4s.Header
import org.http4s.ParseResult
import org.typelevel.ci.CIString

import htmx4s.constants.HtmxRequestHeaders

/** HX-Source request header: the element that triggered the request.
  *
  * @param tag
  *   the (lower case) tag name of the element, e.g. `button`
  * @param id
  *   the id of the element, if it has one
  */
final case class HxSource(tag: String, id: Option[String]):
  def render: String = ElementIdentifier.render(tag, id)

object HxSource:
  val name: CIString = CIString(HtmxRequestHeaders.hxSource)

  def apply(tag: String, id: String): HxSource = HxSource(tag, Some(id))

  def parse(s: String): ParseResult[HxSource] =
    ElementIdentifier.parse(name.toString, s).map(HxSource.apply.tupled)

  given Header[HxSource, Header.Single] =
    Header.create(name, _.render, parse)
