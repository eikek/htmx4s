package htmx4s.constants

/** The swap methods of `hx-swap`.
  *
  * @see
  *   https://four.htmx.org/reference/attributes/hx-swap
  */
enum SwapStyle(val render: String):
  /** Replaces content inside the element. */
  case InnerHtml extends SwapStyle("innerHTML")

  /** Replaces the entire element. */
  case OuterHtml extends SwapStyle("outerHTML")

  /** Replaces the text content of the element, without parsing the response as HTML. */
  case TextContent extends SwapStyle("textContent")

  /** Inserts content before the element (alias `before`). */
  case BeforeBegin extends SwapStyle("beforebegin")

  /** Inserts content as first child (alias `prepend`). */
  case AfterBegin extends SwapStyle("afterbegin")

  /** Inserts content as last child (alias `append`). */
  case BeforeEnd extends SwapStyle("beforeend")

  /** Inserts content after the element (alias `after`). */
  case AfterEnd extends SwapStyle("afterend")

  /** Morphs content inside the element, preserving state and focus. */
  case InnerMorph extends SwapStyle("innerMorph")

  /** Morphs the entire element, preserving state and focus. */
  case OuterMorph extends SwapStyle("outerMorph")

  /** Morphs the target's attributes, then replaces its children. */
  case OuterSync extends SwapStyle("outerSync")

  /** Removes the element (ignores response content). */
  case Delete extends SwapStyle("delete")

  /** Doesn't insert content (out of band swaps still happen). */
  case None extends SwapStyle("none")

  /** Updates existing elements by id and inserts new ones. Requires the `hx-upsert`
    * extension.
    */
  case Upsert extends SwapStyle("upsert")

object SwapStyle:
  /** Alternative names htmx accepts for some styles. */
  val aliases: Map[String, SwapStyle] = Map(
    "before" -> BeforeBegin,
    "after" -> AfterEnd,
    "prepend" -> AfterBegin,
    "append" -> BeforeEnd
  )

  def fromString(s: String): Either[String, SwapStyle] =
    SwapStyle.values
      .find(_.render.equalsIgnoreCase(s))
      .orElse(aliases.get(s.toLowerCase))
      .toRight(s"Invalid swap style: $s")
