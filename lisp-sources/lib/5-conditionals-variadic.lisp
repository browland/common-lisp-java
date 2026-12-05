;; Conditionals which need loop macros to already exist.

(defmacro and (&rest bools)
  `(do ((others (cdr ',bools) (cdr others))
        (curr (car ',bools) (car others)))
    ((cond
      ((not curr) t)
      ((eq others nil) t)) curr)))

(defmacro or (&rest bools)
  `(do ((others (cdr ',bools) (cdr others))
        (curr (car ',bools) (car others)))
    ((cond
      (curr t)
      ((eq others nil) t)) curr)))

