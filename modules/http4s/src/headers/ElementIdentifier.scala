package htmx4s.http4s.headers

import org.http4s.ParseFailure
import org.http4s.ParseResult
import org.http4s.Uri

/** The element identifier htmx uses in the `HX-Source` and `HX-Target` request headers:
  * `tag#id`, or just `tag` if the element has no id. The id is URI encoded.
  */
private[headers] object ElementIdentifier:

  def render(tag: String, id: Option[String]): String =
    id match
      case Some(i) => s"$tag#${Uri.encode(i)}"
      case None    => tag

  def parse(headerName: String, s: String): ParseResult[(String, Option[String])] =
    s.trim.span(_ != '#') match
      case ("", _) => Left(ParseFailure(s"Invalid $headerName header value", s))
      case (t, "") => Right(t.toLowerCase -> None)
      case (t, idx) =>
        val id = Uri.decode(idx.drop(1))
        Right(t.toLowerCase -> Option(id).filter(_.nonEmpty))
