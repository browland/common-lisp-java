#|
Test that we can load this grid in, using just string literals for now.

#...#
.....
.....
.....
#...#
|#

(defvar *row1* "#...#")
(defvar *row2* ".....")
(defvar *row3* ".....")
(defvar *row4* ".....")
(defvar *row5* "#...#")

(defvar *rows* (list *row1* *row2* *row3* *row4* *row5*))

(let ((grid-dim (%str-len (car *rows*))))
  (format t "grid dim ~S" grid-dim))

(nth 0 '(1 2 3))

(defun isSquare (rows)
  (let ((grid-dim (%str-len (car rows))))
    (let ((tl-char (%char-at (nth 0 rows) 0))
          (tr-char (%char-at (nth 0 rows) (- grid-dim 1)))
          (bl-char (%char-at (nth (- grid-dim 1) rows) 0))
          (br-char (%char-at (nth (- grid-dim 1) rows) (- grid-dim 1))))
      (and
        (eq #\# tl-char)
        (eq #\# tr-char)
        (eq #\# bl-char)
        (eq #\# br-char)))))

(isSquare *rows*)
