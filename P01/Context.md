# P01 Context Sketch

~~~text
                 concert details / capacity
        +--------------------------------------+
        |                                      v
+---------------+                       +--------------------------+
| Claire        |                       | Ticket Booking App       |
| organiser     |---------------------->|                          |
|               | creates concert       | Availability              |
+---------------+                       | Booking rules              |
                                        | Saved booking list         |
+---------------+  view / book / check  | Booking status lookup      |
| Customer      |<--------------------->|                          |
| Alex / Emma   | result + reference    +------------+-------------+
+---------------+                                    |
                                                     | saved record
                                                     v
                                           +----------------------+
                                           | Booking Storage      |
                                           +----------------------+
~~~

The customer and organiser are outside the proposed software boundary. Availability, booking rules, saved records and status lookup are inside. Email/SMS is not required by P01; a future Notification component must not be confused with the saved booking record. This is a conceptual context sketch, not a deployment diagram or evidence of a running system.
