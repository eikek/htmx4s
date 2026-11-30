package htmx4s.http4s.headers

import org.http4s.Header
import org.http4s.ParseResult
import org.typelevel.ci.CIString

import htmx4s.constants.HtmxRequestHeaders

/** HX-Target request header: the element that will receive the response. It is only sent
  * if a target is specified.
  *
  * @param tag
  *   the (lower case) tag name of the element, e.g. `div`
  * @param id
  *   the id of the element, if it has one
  */
final case class HxTarget(tag: String, id: Option[String]):
  def render: String = ElementIdentifier.render(tag, id)

object HxTarget:
  val name: CIString = CIString(HtmxRequestHeaders.hxTarget)

  def apply(tag: String, id: String): HxTarget = HxTarget(tag, Some(id))

  def parse(s: String): ParseResult[HxTarget] =
    ElementIdentifier.parse(name.toString, s).map(HxTarget.apply.tupled)

  given Header[HxTarget, Header.Single] =
    Header.create(name, _.render, parse)
