package htmx4s.constants

import scala.annotation.tailrec

/** Reads `hx-swap` modifiers, written in a subset of HCON (htmx configuration object
  * notation): `key:value` pairs separated by whitespace or commas. Values can be quoted
  * with `'` or `"` to contain whitespace, commas or colons. A key without a value means
  * `true`.
  *
  * This reads what [[SwapModifier.render]] produces. It isn't a full HCON parser.
  *
  * @see
  *   https://four.htmx.org/docs/hcon-guide/
  */
private[constants] object Hcon:

  def parse(s: String): Either[String, List[(String, String)]] =
    tokens(s.toList, "", None, Vector.empty).map(_.toList.map { token =>
      token.indexOf(':') match
        case -1 => token -> "true"
        case n  => token.take(n) -> token.drop(n + 1)
    })

  /** Splits at whitespace and commas outside of quotes, removing the quotes. */
  @tailrec
  private def tokens(
      in: List[Char],
      current: String,
      quote: Option[Char],
      result: Vector[String]
  ): Either[String, Vector[String]] =
    def flushed = if (current.isEmpty) result else result :+ current
    (in, quote) match
      case (Nil, Some(q))                 => Left(s"Missing closing quote ($q)")
      case (Nil, None)                    => Right(flushed)
      case (c :: rest, Some(q)) if c == q => tokens(rest, current, None, result)
      case (c :: rest, Some(_))           => tokens(rest, current + c, quote, result)
      case (c :: rest, None) if c.isWhitespace || c == ',' =>
        tokens(rest, "", None, flushed)
      case (c :: rest, None) if c == '\'' || c == '"' =>
        tokens(rest, current, Some(c), result)
      case (c :: rest, None) => tokens(rest, current + c, None, result)
