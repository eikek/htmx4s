package htmx4s.scalatags

import scalatags.Text
import scalatags.text

trait Bundle
    extends Text.Cap
    with text.Tags
    with text.Tags2
    with Text.Aggregate
    with HtmxTagValues:
  object css extends Text.Cap with Text.Styles with Text.Styles2
  object attr
      extends Text.Cap
      with Text.Attrs
      with HtmxAttributes[text.Builder, String, String]

  val cls = attr.cls

  def hxOn(event: String): Attr = attr(s"hx-on:$event")

  extension (sc: StringContext) def hxOn(args: Any*): Attr = attr(s"hx-on:${sc.s(args*)}")

  /** `hx-status:<code>`: overrides swap behavior for responses with the given status. The
    * code can be a pattern like `4xx` or `50x`.
    *
    * @see
    *   https://four.htmx.org/reference/attributes/hx-status
    */
  def hxStatus(code: String): Attr = attr(s"hx-status:$code")

  /** `hx-status:<code>`: overrides swap behavior for responses with the given status. */
  def hxStatus(code: Int): Attr = hxStatus(code.toString)

  extension (a: Attr)
    /** `<name>:inherited`: descendants inherit this attribute.
      *
      * @see
      *   https://four.htmx.org/docs/#attribute-inheritance
      */
    def inherited: Attr = a.copy(name = s"${a.name}:inherited")

    /** `<name>:append`: appends the value to the inherited one instead of replacing it. */
    def append: Attr = a.copy(name = s"${a.name}:append")

    /** `<name>:inherited:append`: appends the value to the inherited one, and descendants
      * inherit the result.
      */
    def inheritedAppend: Attr = a.copy(name = s"${a.name}:inherited:append")

object Bundle extends Bundle
