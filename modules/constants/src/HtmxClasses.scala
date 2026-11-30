package htmx4s.constants

/** CSS classes htmx applies to elements during requests and swaps.
  *
  * @see
  *   https://four.htmx.org/docs
  */
trait HtmxClasses {

  /** Applied to a new piece of content before it is swapped, removed after it is settled. */
  val htmxAdded = "htmx-added"

  /** Elements with this class are shown (opacity:1) while a `htmx-request` class is
    * present on them or a parent.
    */
  val htmxIndicator = "htmx-indicator"

  /** Applied to either the element or the element specified with `hx-indicator` while a
    * request is ongoing.
    */
  val htmxRequest = "htmx-request"

  /** Applied to a target after content is swapped, removed after it is settled. */
  val htmxSettling = "htmx-settling"

  /** Applied to a target before any content is swapped, removed after it is swapped. */
  val htmxSwapping = "htmx-swapping"
}
object HtmxClasses extends HtmxClasses
