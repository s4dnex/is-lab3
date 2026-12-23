#let project(
  work_type: "ЛАБОРАТОРНАЯ РАБОТА",
  report_number: "0",
  discipline: "-",
  variant: "-",
  work_name: "-",
  students: ("-", ),
  group: "-",
  potok: "-",
  teacher_gender: "M",
  teacher: "-",
  city: "Санкт-Петербург",
  year: datetime.today().year(),
  body
) = {
  // Шрифт
  set text(font: "New Computer Modern", size: 14pt, lang: "ru")
  
  // Формат страницы
  set page(
    paper: "a4",
    margin: (left: 3cm, right: 1.5cm, top: 2cm, bottom: 2cm),
    numbering: "1",
    number-align: center,
  )

  // Абзацы
  set par(
    justify: true, 
    first-line-indent: (amount: 1.25cm, all: true), 
    leading: 1.0em
  )

  // Заголовки
  show heading: it => {
    set align(center)
    set text(weight: "bold")
    block(above: 2em, below: 1.5em, it)
  }

  // Ссылки
  show link: it => {
    set text(blue)
    underline(it)
  }

  // Титульный лист 
  set page(numbering: none)
  
  align(center)[
    #set text(size: 12pt)
    МИНИСТЕРСТВО НАУКИ И ВЫСШЕГО ОБРАЗОВАНИЯ \ РОССИЙСКОЙ ФЕДЕРАЦИИ
    
    #v(1em)
    ФЕДЕРАЛЬНОЕ ГОСУДАРСТВЕННОЕ АВТОНОМНОЕ \ ОБРАЗОВАТЕЛЬНОЕ УЧРЕЖДЕНИЕ ВЫСШЕГО ОБРАЗОВАНИЯ
    
    «Национальный исследовательский университет ИТМО»
    
    #v(1em)
    ФАКУЛЬТЕТ ПРОГРАММНОЙ ИНЖЕНЕРИИ И \ КОМПЬЮТЕРНОЙ ТЕХНИКИ
  ]

  v(4fr)

  align(center)[
    #text(weight: "bold", size: 16pt)[#work_type]
    
    по дисциплине
    
    «#upper(discipline)»

    #if (work_name != "-") { 
      v(3em) 
      align(center)[
        #text(size: 16pt, weight: "bold")[#work_name]
      ]
    }
    
    #if (variant != "-") {
        [#v(1em) \ Вариант: #text(weight: "bold")[#variant]]
    }
  ]

  v(3fr)

align(right)[
    #block(width: 50%, 
      if (students.len() == 1) [*Выполнил:* \ #students.join(",\n")] else [*Выполнили:* \ #students.join(",\n")]
      + (if (group != "-") [,\ студент группы #group] else { [] })
      + (if (potok != "-") [,\ поток #potok] else { [] })
      + [ #v(1em) ] 
      + (if (teacher_gender == "F") [*Проверила:* \ #teacher] else { [*Проверил:* \ #teacher] })
    )
  ]

  v(4fr)

  align(center)[
    г. #city, #year
  ]
  
  pagebreak()

  // Оглавление
  //
  set page(numbering: "1")
  counter(page).update(2)

  // Настройка вида оглавления
  // show outline.entry: it => {
  //   text(it.element.body)
  //   box(width: 1fr, repeat[.])
  //   // it.page
  // }
  
  // Заголовок оглавления
  align(center)[#text(size: 16pt, weight: "bold")[Содержание]]
  v(1em)
  outline(title: none, indent: auto, depth: 2)
  pagebreak()

  // Основной текст
  body
}