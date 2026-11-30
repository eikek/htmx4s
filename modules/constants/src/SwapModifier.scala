package htmx4s.constants

import scala.concurrent.duration.*
import scala.util.Try

/** A modifier of `hx-swap`. Modifiers are written in HCON syntax (`key:value`).
  *
  * @see
  *   https://four.htmx.org/reference/attributes/hx-swap#modifiers
  */
trait SwapModifier:
  def render: String

object SwapModifier:

  /** Whether to use the View Transitions API. */
  final case class Transition(flag: Boolean = true) extends SwapModifier:
    val render = s"transition:$flag"

  /** Delay before the swap. */
  final case class Swap(duration: FiniteDuration) extends SwapModifier:
    val render = s"swap:${duration.toMillis}ms"

  /** Delay between the swap and the settle phase. */
  final case class Settle(duration: FiniteDuration) extends SwapModifier:
    val render = s"settle:${duration.toMillis}ms"

  /** Prevents updating the page title. */
  final case class IgnoreTitle(flag: Boolean = true) extends SwapModifier:
    val render = s"ignoreTitle:$flag"

  /** Scrolls the target (or `scrollTarget`) to the top or bottom. */
  final case class Scroll(pos: ScrollPosition) extends SwapModifier:
    val render = s"scroll:${pos.render}"

  /** The element to scroll instead of the target, a CSS or extended selector or `window`. */
  final case class ScrollTarget(selector: String) extends SwapModifier:
    val render = s"scrollTarget:${quote(selector)}"

  /** Scrolls the target (or `showTarget`) into the viewport. `None` disables it (e.g. for
    * boosted forms that default to `show:top`).
    */
  final case class Show(pos: Option[ScrollPosition]) extends SwapModifier:
    val render = s"show:${pos.map(_.render).getOrElse("none")}"

  object Show:
    val top: Show = Show(Some(ScrollPosition.Top))
    val bottom: Show = Show(Some(ScrollPosition.Bottom))
    val none: Show = Show(scala.None)

  /** The element to show instead of the target, a CSS or extended selector or `window`. */
  final case class ShowTarget(selector: String) extends SwapModifier:
    val render = s"showTarget:${quote(selector)}"

  /** Whether restoring focus after a swap scrolls the focused element into view. */
  final case class FocusScroll(flag: Boolean) extends SwapModifier:
    val render = s"focusScroll:$flag"

  /** Sets the swap target, alternative to `hx-target`. */
  final case class Target(selector: String) extends SwapModifier:
    val render = s"target:${quote(selector)}"

  /** Whether the response's outer element is removed. */
  final case class Strip(flag: Boolean) extends SwapModifier:
    val render = s"strip:$flag"

  /** Whether to swap the main target when no main content remains (e.g. after out of band
    * swaps were extracted).
    */
  final case class SwapEmpty(flag: Boolean = true) extends SwapModifier:
    val render = s"swapEmpty:$flag"

  /** Quotes a value if it contains characters that would end a bare HCON value. */
  private[constants] def quote(value: String): String =
    if (
      !value.exists(c => c.isWhitespace || c == ',' || c == ':' || c == '"' || c == '\'')
    )
      value
    else if (value.contains('\'')) s""""$value""""
    else s"'$value'"

  /** Parses a single `key:value` pair. */
  def fromString(s: String): Either[String, SwapModifier] =
    Hcon.parse(s).flatMap {
      case List((k, v)) => fromKeyValue(k, v)
      case _            => Left(s"Invalid swap modifier: $s")
    }

  def fromKeyValue(name: String, value: String): Either[String, SwapModifier] =
    lazy val bool = value.trim.toLowerCase match
      case "true"  => Right(true)
      case "false" => Right(false)
      case _       => Left(s"Invalid boolean value for $name: $value")
    lazy val duration = parseDuration(value)
    lazy val pos = ScrollPosition.fromString(value)
    lazy val nonEmpty =
      Option(value.trim).filter(_.nonEmpty).toRight(s"Missing value for $name")
    name match
      case "transition"                             => bool.map(Transition.apply)
      case "swap"                                   => duration.map(Swap.apply)
      case "settle"                                 => duration.map(Settle.apply)
      case "ignoreTitle"                            => bool.map(IgnoreTitle.apply)
      case "scroll"                                 => pos.map(Scroll.apply)
      case "scrollTarget"                           => nonEmpty.map(ScrollTarget.apply)
      case "show" if value.equalsIgnoreCase("none") => Right(Show.none)
      case "show"                                   => pos.map(p => Show(Some(p)))
      case "showTarget"                             => nonEmpty.map(ShowTarget.apply)
      case "focusScroll"                            => bool.map(FocusScroll.apply)
      case "target"                                 => nonEmpty.map(Target.apply)
      case "strip"                                  => bool.map(Strip.apply)
      case "swapEmpty"                              => bool.map(SwapEmpty.apply)
      case _ => Left(s"Invalid swap modifier name: $name")

  /** htmx accepts plain numbers (milliseconds) or intervals like `200ms`, `1s`, `1m`. */
  private def parseDuration(s: String): Either[String, FiniteDuration] =
    val v = s.trim
    if (v.nonEmpty && v.forall(_.isDigit)) Right(v.toLong.millis)
    else
      Try(Duration(v)).toEither.left
        .map(_.getMessage)
        .flatMap:
          case fd: FiniteDuration => Right(fd)
          case d                  => Left(s"Not a finite duration: $d")
