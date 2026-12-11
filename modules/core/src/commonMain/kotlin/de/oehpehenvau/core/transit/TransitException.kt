package de.oehpehenvau.core.transit

/** Why a request to the timetable source failed, see `transit-data-access` "Kinds of failure". */
sealed class TransitException(message: String, cause: Throwable? = null) :
  Exception(message, cause) {

  /** The source could not be reached: no network, a timeout, or a failed connection. */
  class Unreachable(cause: Throwable) : TransitException("The source cannot be reached", cause)

  /** The source answered with a server error. */
  class SourceFailed(val status: Int, val sourceMessage: String?) :
    TransitException("The source failed with HTTP $status: ${sourceMessage.orEmpty()}")

  /** The source answered that it gets too many requests. */
  class Overloaded : TransitException("The source is overloaded")

  /** The source rejected the request as invalid, with its own explanation. */
  class Rejected(val status: Int, val sourceMessage: String?) :
    TransitException("The source rejected the request: ${sourceMessage.orEmpty()}")

  /** A connection to refresh is no longer known to the source. */
  class NotFound : TransitException("The connection is no longer known to the source")
}
