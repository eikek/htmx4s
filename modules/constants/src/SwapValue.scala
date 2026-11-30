package htmx4s.constants

/** A value for `hx-swap` (or the `HX-Reswap` header): an optional swap style followed by
  * modifiers. If the style is omitted, htmx uses its default (`innerHTML`).
  */
final case class SwapValue(style: Option[SwapStyle], modifiers: Seq[SwapModifier]):
  val render: String =
    (style.map(_.render).toSeq ++ modifiers.map(_.render)).mkString(" ")

  def withModifiers(mods: SwapModifier*): SwapValue =
    copy(modifiers = modifiers ++ mods)

object SwapValue:
  def apply(style: SwapStyle, modifiers: Seq[SwapModifier] = Seq.empty): SwapValue =
    SwapValue(Some(style), modifiers)

  def of(style: SwapStyle, mods: SwapModifier*): SwapValue =
    SwapValue(Some(style), mods)

  /** A value with modifiers only, using the default swap style. */
  def modifiers(mods: SwapModifier*): SwapValue =
    SwapValue(None, mods)

  def parse(s: String): Either[String, SwapValue] =
    val str = s.trim
    // like htmx: the first token is the style, unless it is a `key:value` modifier
    val (style, rest) =
      if (str.isEmpty || str.takeWhile(!_.isWhitespace).contains(':')) (None, str)
      else
        val (st, r) = str.span(!_.isWhitespace)
        (Some(st), r.trim)
    for
      st <- style match
        case Some(name) => SwapStyle.fromString(name).map(Some(_))
        case None       => Right(None)
      pairs <- Hcon.parse(rest)
      mods <- pairs.foldLeft(Right(Vector.empty): Either[String, Vector[SwapModifier]]) {
        case (res, (k, v)) =>
          res.flatMap(list => SwapModifier.fromKeyValue(k, v).map(list :+ _))
      }
    yield SwapValue(st, mods)
