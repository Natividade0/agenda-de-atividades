from playwright.sync_api import sync_playwright, expect
with sync_playwright() as pw:
 b=pw.chromium.launch(args=['--no-sandbox'])
 p=b.new_page(viewport={'width':1100,'height':720},has_touch=True)
 errors=[]
 p.on('pageerror',lambda e:(print(e),errors.append(str(e))))
 p.set_default_timeout(6000)
 p.goto('http://127.0.0.1:8123')
 c=p.click
 def pa(name): c('.folder:has-text("'+name+'")')
 def reload():
  expect(p.locator('#save')).to_have_text('Salvo')
  p.reload()
  p.wait_for_selector('.folder')
 def count():return p.evaluate('historyInk.length')
 def pixels():return p.evaluate('ctx.getImageData(0,0,sheet.width,sheet.height).data.some(v=>v)')
 p.wait_for_selector('.folder')
 assert p.locator('.folder').count()==8

 pa('Matriz');c('#add');p.fill('#title','Visita');p.fill('#details','abc');p.fill('#date','2024-02-29');c('.primary:text("Salvar")')
 p.select_option('article select','1');reload();pa('Matriz')
 assert p.input_value('article select')=='1'
 c('article button');p.fill('#title','Visita alterada');c('#form .primary')
 c('#bookTab')
 p.wait_for_timeout(150)
 p.mouse.move(70,200);p.mouse.down();p.mouse.move(500,350,steps=20);p.mouse.up()
 p.touchscreen.tap(90,270)
 p.evaluate("""()=>{for(let i=0;i<3;i++)sheet.dispatchEvent(new PointerEvent(['pointerdown','pointermove','pointerup'][i],{pointerId:1,pointerType:'pen',button:0,pressure:.2+i*.3,clientX:150+i*50,clientY:320}))}""")
 print(count(),errors)
 assert count()==3 and pixels()
 assert p.evaluate('historyInk[2].points[0][2]<historyInk[2].points[1][2]')
 c('#eraser');p.mouse.click(70,200);c('#undo');c('#redo');assert count()==4
 c('#clear');c('#yes');expect(p.locator('#clear')).to_be_disabled();assert not pixels();c('#undo');assert pixels()
 c('#back');pa('Guariba');assert not p.locator('article').count();c('#bookTab');assert not pixels()
 p.mouse.click(110,300);reload();pa('Matriz');assert 'alterada' in p.inner_text('article')
 c('#bookTab');assert count()==4 and pixels()
 for w,h in [(760,1100),(360,760),(1280,800)]:
  p.set_viewport_size(dict(width=w,height=h));p.wait_for_timeout(150)
  assert pixels() and p.evaluate('document.body.scrollWidth<=innerWidth')
 c('#tasksTab');c('article .danger');c('#yes');expect(p.locator('article')).to_have_count(0);reload();pa('Matriz');assert not p.locator('article').count()
 c('#back');c('#theme');reload();assert p.evaluate('dark')
 pa('Guariba');c('#bookTab');assert count()==1 and pixels()
 assert not errors,errors
 print('PASS')
