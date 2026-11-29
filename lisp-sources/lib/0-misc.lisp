; Native function exists for this; worth trying to maintain as a macro, as that's how it is in CL?
;(defmacro incf (sym)
;   `(setq ,sym (+ ,sym 1)))

(let ((foo 1))
    (incf foo)
    foo)
